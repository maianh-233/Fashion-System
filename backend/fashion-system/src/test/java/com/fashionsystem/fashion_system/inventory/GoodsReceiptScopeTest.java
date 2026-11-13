package com.fashionsystem.fashion_system.inventory;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import com.fashionsystem.fashion_system.dto.*;
import com.fashionsystem.fashion_system.entity.*;
import com.fashionsystem.fashion_system.exception.BusinessException;
import com.fashionsystem.fashion_system.mapper.*;
import com.fashionsystem.fashion_system.repository.*;
import com.fashionsystem.fashion_system.notification.*;
import java.util.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import com.fashionsystem.fashion_system.organization.StoreAccessService;
import com.fashionsystem.fashion_system.catalog.Product;
import com.fashionsystem.fashion_system.catalog.ProductRepository;
import com.fashionsystem.fashion_system.catalog.ProductVariant;
import com.fashionsystem.fashion_system.catalog.ProductVariantRepository;
@ExtendWith(MockitoExtension.class)
class GoodsReceiptScopeTest {
 @Mock GoodsReceiptRepository repository;
 @Mock GoodsReceiptItemRepository items;
 @Mock SupplierRepository suppliers;
 @Mock ProductVariantRepository variants;
 @Mock ProductRepository products;
 @Mock InventoryService inventory;
 @Mock StoreAccessService access;
 @Mock NotificationIntentPublisher notificationIntents;
 GoodsReceiptService service;
 UUID actor = UUID.randomUUID(), store = UUID.randomUUID(), id = UUID.randomUUID(), supplier = UUID.randomUUID(), product = UUID.randomUUID(), variant = UUID.randomUUID();
 @BeforeEach void setup() {
  service = new GoodsReceiptService(repository,items,suppliers,variants,products,new GoodsReceiptMapper(),new GoodsReceiptItemMapper(),inventory,access,notificationIntents,org.mockito.Mockito.mock(com.fashionsystem.fashion_system.inventory.WarehouseDisplayNames.class));
 }
 private GoodsReceipt document(String status) { return GoodsReceipt.builder().id(id).storeId(store).supplierId(supplier).status(status) .build(); }
 private void locked(GoodsReceipt document) { when(repository.findByIdForUpdate(id)).thenReturn(Optional.of(document)); }
 private void validItems() {
  when(suppliers.existsById(supplier)).thenReturn(true);
  when(items.findAllByReceiptIdOrderByCreatedAtAsc(id)).thenReturn(List.of(GoodsReceiptItem.builder().productId(product).productVariantId(variant).quantity(2).targetChannel("ONLINE") .costPrice(BigDecimal.ONE).build()));
  when(variants.findById(variant)).thenReturn(Optional.of(ProductVariant.builder().id(variant).productId(product).build()));
 }
 @Test void detailChecksPersistedStoreAndPermission() {
  when(repository.findById(id)).thenReturn(Optional.of(document("DRAFT")));
  when(access.require(actor,store,"IMPORT_RECEIPT_VIEW")).thenThrow(BusinessException.forbidden("denied"));
  assertThatThrownBy(() -> service.getById(actor,id)).isInstanceOf(BusinessException.class);
 }
 @Test void completeChecksScopeBeforeStock() {
  locked(document("CONFIRMED"));
  when(access.require(actor,store,"IMPORT_RECEIPT_COMPLETE")).thenThrow(BusinessException.forbidden("denied"));
  assertThatThrownBy(() -> service.complete(actor,id)).isInstanceOf(BusinessException.class);
  verifyNoInteractions(inventory,items);
 }
 @Test void confirmationNeverMutatesInventory() {
  var d=document("PENDING_CONFIRMATION");d.setReceivedBy(UUID.randomUUID());d.setReceiptCode("PN000123");locked(d);validItems();
  when(repository.save(d)).thenReturn(d);
  var result=service.approve(actor,id);
  assertThat(result.getStatus()).isEqualTo("CONFIRMED");
  assertThat(result.getApprovedBy()).isEqualTo(actor);
  assertThat(result.getConfirmedAt()).isNotNull();
  verifyNoInteractions(inventory);
  verify(notificationIntents).publish(argThat(intent -> intent.action() == NotificationIntent.Action.APPROVED
      && intent.workflow() == NotificationIntent.Workflow.IMPORT_RECEIPT
      && intent.creatorUserId().equals(d.getReceivedBy())));
 }
 @Test void completionAppliesStockOnceAndRecordsActor() {
  var d=document("CONFIRMED");locked(d);validItems();when(repository.save(d)).thenReturn(d);
  var result=service.complete(actor,id);
  assertThat(result.getStatus()).isEqualTo("COMPLETED");
  assertThat(result.getCompletedBy()).isEqualTo(actor);
  assertThat(result.getCompletedAt()).isNotNull();
  assertThatThrownBy(() -> service.complete(actor,id)).isInstanceOf(BusinessException.class);
  verify(inventory,times(1)).receiveChannel(store,variant,2,"ONLINE",id,actor);
 }
 @Test void draftCannotComplete() {
  locked(document("DRAFT"));
  assertThatThrownBy(() -> service.complete(actor,id)).isInstanceOf(BusinessException.class);
  verifyNoInteractions(inventory);
 }
 @Test void confirmedNeedsReasonToCancelAndCannotBeEdited() {
  var d=document("CONFIRMED");locked(d);when(repository.save(d)).thenReturn(d);
  assertThatThrownBy(() -> service.cancel(actor,id)).isInstanceOf(BusinessException.class);
  assertThatThrownBy(() -> service.update(actor,id, new GoodsReceiptRequest())).isInstanceOf(BusinessException.class);
  var result=service.cancel(actor,id," Nhà cung cấp không giao ");
  assertThat(result.getStatus()).isEqualTo("CANCELLED");
  assertThat(result.getCancelReason()).isEqualTo("Nhà cung cấp không giao");
  verifyNoInteractions(inventory);
 }
 @Test void completedCannotBeCancelled() {
  locked(document("COMPLETED"));
  assertThatThrownBy(() -> service.cancel(actor,id,"Sai")).isInstanceOf(BusinessException.class);
 }
 private GoodsReceiptItem twoLines(GoodsReceipt d) {
  var line=GoodsReceiptItem.builder().id(UUID.randomUUID()).sku("A").productId(product).productVariantId(variant).quantity(10).targetChannel("ONLINE").costPrice(new java.math.BigDecimal("100")).total(new java.math.BigDecimal("1000")).build();
  var full=GoodsReceiptItem.builder().id(UUID.randomUUID()).sku("B").productId(product).productVariantId(variant).quantity(3).targetChannel("OFFLINE").costPrice(new java.math.BigDecimal("50")).total(new java.math.BigDecimal("150")).build();
  when(suppliers.existsById(supplier)).thenReturn(true);
  when(items.findAllByReceiptIdOrderByCreatedAtAsc(id)).thenReturn(List.of(line,full));
  when(variants.findById(variant)).thenReturn(Optional.of(ProductVariant.builder().id(variant).productId(product).build()));
  lenient().when(repository.save(d)).thenReturn(d);
  return line;
 }
 @Test void shortDeliveryStocksOnlyWhatArrivedAndKeepsOrderedQuantity() {
  var d=document("CONFIRMED");locked(d);var line=twoLines(d);
  var result=service.complete(actor,id,java.util.Map.of(line.getId(),7));
  assertThat(result.getStatus()).isEqualTo("COMPLETED");
  assertThat(line.getQuantity()).isEqualTo(7);
  assertThat(line.getOrderedQuantity()).isEqualTo(10);
  assertThat(line.getTotal()).isEqualByComparingTo("700");
  assertThat(d.getTotalQuantity()).isEqualTo(10);
  assertThat(d.getTotalAmount()).isEqualByComparingTo("850");
  verify(inventory).receiveChannel(store,variant,7,"ONLINE",id,actor);
  verify(inventory).receiveChannel(store,variant,3,"OFFLINE",id,actor);
 }
 @Test void lineThatDidNotArriveIsSkipped() {
  var d=document("CONFIRMED");locked(d);var line=twoLines(d);
  service.complete(actor,id,java.util.Map.of(line.getId(),0));
  verify(inventory,never()).receiveChannel(any(),any(),org.mockito.ArgumentMatchers.eq(0),any(),any(),any());
  verify(inventory,times(1)).receiveChannel(any(),any(),anyInt(),any(),any(),any());
 }
 @Test void receivingMoreThanOrderedOrNothingIsRejected() {
  var d=document("CONFIRMED");locked(d);var line=twoLines(d);
  assertThatThrownBy(() -> service.complete(actor,id,java.util.Map.of(line.getId(),11))).isInstanceOf(BusinessException.class);
  assertThatThrownBy(() -> service.complete(actor,id,java.util.Map.of(UUID.randomUUID(),1))).isInstanceOf(BusinessException.class);
  verifyNoInteractions(inventory);
 }
 @Test void deleteCancelsWithoutDeletingHistory() {
  var d=document("DRAFT");locked(d);when(repository.save(d)).thenReturn(d);
  service.delete(actor,id);
  assertThat(d.getStatus()).isEqualTo("CANCELLED");
  verify(repository,never()).delete(any());
 }
 @Test void updateCannotMoveReceipt() {
  locked(document("DRAFT"));
  assertThatThrownBy(() -> service.update(actor,id,GoodsReceiptRequest.builder().storeId(UUID.randomUUID()).build())).isInstanceOf(BusinessException.class);
  verify(repository,never()).save(any());
 }
 @Test void createGeneratesCodeAndCreator() {
  when(access.require(actor,store,"IMPORT_RECEIPT_CREATE")).thenReturn(store);
  when(suppliers.existsById(supplier)).thenReturn(true);
  when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
  var result=service.create(actor,GoodsReceiptRequest.builder().storeId(store).supplierId(supplier) .build());
  assertThat(result.getReceiptCode()).matches("IMP-[0-9]{8}-[a-f0-9]{32}");
  assertThat(result.getReceivedBy()).isEqualTo(actor);
  assertThat(result.getStatus()).isEqualTo("DRAFT");
 }
 @Test void itemVariantMustBelongToProduct() {
  locked(document("DRAFT"));
  when(variants.findById(variant)).thenReturn(Optional.of(ProductVariant.builder().id(variant).productId(UUID.randomUUID()).build()));
  assertThatThrownBy(() -> service.addItem(actor,id,GoodsReceiptItemRequest.builder().productId(product).productVariantId(variant).quantity(2).targetChannel("ONLINE") .costPrice(BigDecimal.ONE).build())).isInstanceOf(BusinessException.class);
  verify(items,never()).save(any());
 }

 @Test void submitRequiresItemsAndDoesNotTouchStock() {
  var d=document("DRAFT");locked(d);
  when(suppliers.existsById(supplier)).thenReturn(true);
  when(items.findAllByReceiptIdOrderByCreatedAtAsc(id)).thenReturn(List.of());
  assertThatThrownBy(() -> service.submit(actor,id)).isInstanceOf(BusinessException.class);
  assertThat(d.getStatus()).isEqualTo("DRAFT");
  verifyNoInteractions(inventory);
  verifyNoInteractions(notificationIntents);
 }
 @Test void submitTransitionsWithoutStockMutation() {
  var d=document("DRAFT");d.setReceiptCode("PN000123");locked(d);validItems();when(repository.save(d)).thenReturn(d);
  assertThat(service.submit(actor,id).getStatus()).isEqualTo("PENDING_CONFIRMATION");
  verifyNoInteractions(inventory);
  verify(notificationIntents).publish(argThat(intent -> intent.action() == NotificationIntent.Action.SUBMITTED
      && intent.workflow() == NotificationIntent.Workflow.IMPORT_RECEIPT
      && intent.actorUserId().equals(actor) && intent.storeId().equals(store)));
 }
 @Test void completionNotifiesCreatorAndApprover() {
  UUID creator=UUID.randomUUID(), approver=UUID.randomUUID();
  var d=document("CONFIRMED");d.setReceivedBy(creator);d.setApprovedBy(approver);d.setReceiptCode("DOC000123");locked(d);validItems();when(repository.save(d)).thenReturn(d);
  service.complete(actor,id);
  verify(notificationIntents).publish(argThat(intent -> intent.action() == NotificationIntent.Action.COMPLETED
      && intent.workflow() == NotificationIntent.Workflow.IMPORT_RECEIPT
      && creator.equals(intent.creatorUserId()) && approver.equals(intent.approverUserId())
      && "CONFIRMED".equals(intent.previousStatus())));
 }
 @Test void cancellationNotifiesWithPreviousStatus() {
  var d=document("PENDING_CONFIRMATION");d.setReceivedBy(UUID.randomUUID());d.setReceiptCode("DOC000123");locked(d);when(repository.save(d)).thenReturn(d);
  assertThat(service.cancel(actor,id).getStatus()).isEqualTo("CANCELLED");
  verify(notificationIntents).publish(argThat(intent -> intent.action() == NotificationIntent.Action.CANCELLED
      && "PENDING_CONFIRMATION".equals(intent.previousStatus()) && intent.actorUserId().equals(actor)));
 }
 @Test void pendingCannotBeResubmitted() {
  locked(document("PENDING_CONFIRMATION"));
  assertThatThrownBy(() -> service.submit(actor,id)).isInstanceOf(BusinessException.class);
  verifyNoInteractions(items);
  verifyNoInteractions(notificationIntents);
 }
 @Test void createRejectsOutOfScopeStoreBeforePersistence() {
  when(access.require(actor,store,"IMPORT_RECEIPT_CREATE")).thenThrow(BusinessException.forbidden("denied"));
  assertThatThrownBy(() -> service.create(actor,GoodsReceiptRequest.builder().storeId(store).build())).isInstanceOf(BusinessException.class);
  verify(repository,never()).save(any());
 }
 @Test void inventoryFailureDoesNotMarkReceiptCompleted() {
  var d=document("CONFIRMED");locked(d);validItems();
  doThrow(BusinessException.invalidState("stock failure")).when(inventory).receiveChannel(store,variant,2,"ONLINE",id,actor);
  assertThatThrownBy(() -> service.complete(actor,id)).isInstanceOf(BusinessException.class);
  assertThat(d.getStatus()).isEqualTo("CONFIRMED");
  assertThat(d.getCompletedAt()).isNull();
  verify(repository,never()).save(any());
 }

 @Test void importRequiresSupplier() {
  assertThatThrownBy(() -> service.create(actor,GoodsReceiptRequest.builder().storeId(store).build())).isInstanceOf(BusinessException.class);
  verify(repository,never()).save(any());
 }
 @Test void negativeCostRejectedBeforeVariantLookup() {
  locked(document("DRAFT"));
  assertThatThrownBy(() -> service.addItem(actor,id,GoodsReceiptItemRequest.builder().productId(product).productVariantId(variant).quantity(1).targetChannel("ONLINE").costPrice(BigDecimal.valueOf(-1)).build())).isInstanceOf(BusinessException.class);
  verifyNoInteractions(variants);
 }

 @Test void pendingHeaderCanBeEditedWithoutChangingCreatorOrCode() {
  var d=document("PENDING_CONFIRMATION");d.setReceiptCode("ORIGINAL");d.setReceivedBy(actor);locked(d);
  when(suppliers.existsById(supplier)).thenReturn(true);
  when(repository.save(d)).thenReturn(d);
  var result=service.update(actor,id,GoodsReceiptRequest.builder().storeId(store).supplierId(supplier).note("updated") .build());
  assertThat(result.getNote()).isEqualTo("updated");
  assertThat(result.getReceiptCode()).isEqualTo("ORIGINAL");
  assertThat(result.getReceivedBy()).isEqualTo(actor);
  assertThat(result.getStatus()).isEqualTo("PENDING_CONFIRMATION");
 }
 @Test void updateRejectsUnauthorizedRequestedStoreBeforeImmutableCheck() {
  locked(document("DRAFT"));UUID other=UUID.randomUUID();
  when(access.require(actor,store,"IMPORT_RECEIPT_UPDATE")).thenReturn(store);
  var failure=BusinessException.forbidden("denied");
  when(access.require(actor,other,"IMPORT_RECEIPT_UPDATE")).thenThrow(failure);
  assertThatThrownBy(() -> service.update(actor,id,GoodsReceiptRequest.builder().storeId(other).build())).isSameAs(failure);
 }

 @Test void lineAmountOverflowRejected() {
  locked(document("DRAFT"));
  when(variants.findById(variant)).thenReturn(Optional.of(ProductVariant.builder().id(variant).productId(product).build()));
  when(products.findById(product)).thenReturn(Optional.of(Product.builder().id(product).name("Product").build()));
  assertThatThrownBy(() -> service.addItem(actor,id,GoodsReceiptItemRequest.builder().productId(product).productVariantId(variant).quantity(Integer.MAX_VALUE).targetChannel("ONLINE").costPrice(new BigDecimal("9999999999.99")).build())).isInstanceOf(BusinessException.class);
  verify(items,never()).save(any());
 }
 @Test void receiptQuantityOverflowRejected() {
  locked(document("DRAFT"));
  UUID itemId=UUID.randomUUID();
  when(items.findByIdAndReceiptId(itemId,id)).thenReturn(Optional.of(GoodsReceiptItem.builder().id(itemId).build()));
  when(items.findAllByReceiptIdOrderByCreatedAtAsc(id)).thenReturn(List.of(
      GoodsReceiptItem.builder().quantity(Integer.MAX_VALUE).total(BigDecimal.ZERO).build(),
      GoodsReceiptItem.builder().quantity(1).total(BigDecimal.ZERO).build()));
  assertThatThrownBy(() -> service.removeItem(actor,id,itemId)).isInstanceOf(BusinessException.class);
  verify(repository,never()).save(any());
 }
 @Test void oversizedPageRejectedBeforeQuery() {
  assertThatThrownBy(() -> service.getList(actor,null,store,null,null,null,null,org.springframework.data.domain.PageRequest.of(0,101))).isInstanceOf(BusinessException.class);
  verifyNoInteractions(repository);
 }
 @Test void invalidStatusFilterIsRejectedBeforeQuery() {
  when(access.require(actor,store,"IMPORT_RECEIPT_VIEW")).thenReturn(store);
  assertThatThrownBy(() -> service.getList(actor,null,store,null,"UNKNOWN",null,null,org.springframework.data.domain.PageRequest.of(0,20)))
      .isInstanceOf(BusinessException.class);
  verifyNoInteractions(repository);
 }
 @Test void dateFilterIncludesWholeToDateUsingExclusiveNextMidnight() {
  when(access.require(actor,store,"IMPORT_RECEIPT_VIEW")).thenReturn(store);
  var page=org.springframework.data.domain.PageRequest.of(0,20);
  var day=java.time.LocalDate.of(2026,10,6);
  when(repository.search("",store,null,"",day.atStartOfDay(),day.plusDays(1).atStartOfDay(),page))
      .thenReturn(org.springframework.data.domain.Page.empty());
  service.getList(actor,"",store,null,"",day,day,page);
  verify(repository).search("",store,null,"",day.atStartOfDay(),day.plusDays(1).atStartOfDay(),page);
 }
}
