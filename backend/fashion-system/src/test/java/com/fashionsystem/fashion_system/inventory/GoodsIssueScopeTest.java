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
import com.fashionsystem.fashion_system.catalog.ProductRepository;
import com.fashionsystem.fashion_system.catalog.ProductVariant;
import com.fashionsystem.fashion_system.catalog.ProductVariantRepository;
@ExtendWith(MockitoExtension.class)
class GoodsIssueScopeTest {
 @Mock GoodsIssueRepository repository;
 @Mock GoodsIssueItemRepository items;
 @Mock SupplierRepository suppliers;
 @Mock ProductVariantRepository variants;
 @Mock ProductRepository products;
 @Mock InventoryService inventory;
 @Mock StoreAccessService access;
 @Mock NotificationIntentPublisher notificationIntents;
 GoodsIssueService service;
 UUID actor = UUID.randomUUID(), store = UUID.randomUUID(), id = UUID.randomUUID(), supplier = UUID.randomUUID(), product = UUID.randomUUID(), variant = UUID.randomUUID();
 @BeforeEach void setup() {
  service = new GoodsIssueService(repository,items,suppliers,variants,products,new GoodsIssueMapper(),new GoodsIssueItemMapper(),inventory,access,notificationIntents,org.mockito.Mockito.mock(com.fashionsystem.fashion_system.inventory.WarehouseDisplayNames.class));
 }
 private GoodsIssue document(String status) { return GoodsIssue.builder().id(id).storeId(store).supplierId(supplier).status(status) .issueType("DAMAGED").build(); }
 private void locked(GoodsIssue document) { when(repository.findByIdForUpdate(id)).thenReturn(Optional.of(document)); }
 private void validItems() {
  when(suppliers.existsById(supplier)).thenReturn(true);
  when(items.findAllByIssueIdOrderByCreatedAtAsc(id)).thenReturn(List.of(GoodsIssueItem.builder().productId(product).productVariantId(variant).quantity(2).sourceChannel("ONLINE") .build()));
  when(variants.findById(variant)).thenReturn(Optional.of(ProductVariant.builder().id(variant).productId(product).build()));
 }
 @Test void detailChecksPersistedStoreAndPermission() {
  when(repository.findById(id)).thenReturn(Optional.of(document("DRAFT")));
  when(access.require(actor,store,"EXPORT_RECEIPT_VIEW")).thenThrow(BusinessException.forbidden("denied"));
  assertThatThrownBy(() -> service.getById(actor,id)).isInstanceOf(BusinessException.class);
 }
 @Test void completeChecksScopeBeforeStock() {
  locked(document("CONFIRMED"));
  when(access.require(actor,store,"EXPORT_RECEIPT_COMPLETE")).thenThrow(BusinessException.forbidden("denied"));
  assertThatThrownBy(() -> service.complete(actor,id)).isInstanceOf(BusinessException.class);
  verifyNoInteractions(inventory,items);
 }
 @Test void confirmationNeverMutatesInventory() {
  var d=document("PENDING_CONFIRMATION");d.setIssuedBy(UUID.randomUUID());d.setIssueCode("PX000123");locked(d);validItems();
  when(repository.save(d)).thenReturn(d);
  var result=service.approve(actor,id);
  assertThat(result.getStatus()).isEqualTo("CONFIRMED");
  assertThat(result.getApprovedBy()).isEqualTo(actor);
  assertThat(result.getConfirmedAt()).isNotNull();
  verifyNoInteractions(inventory);
  verify(notificationIntents).publish(argThat(intent -> intent.action() == NotificationIntent.Action.APPROVED
      && intent.workflow() == NotificationIntent.Workflow.EXPORT_RECEIPT
      && intent.creatorUserId().equals(d.getIssuedBy())));
 }
 @Test void completionAppliesStockOnceAndRecordsActor() {
  var d=document("CONFIRMED");locked(d);validItems();when(repository.save(d)).thenReturn(d);
  var result=service.complete(actor,id);
  assertThat(result.getStatus()).isEqualTo("COMPLETED");
  assertThat(result.getCompletedBy()).isEqualTo(actor);
  assertThat(result.getCompletedAt()).isNotNull();
  assertThatThrownBy(() -> service.complete(actor,id)).isInstanceOf(BusinessException.class);
  verify(inventory,times(1)).exportChannel(store,variant,2,"ONLINE","DAMAGED",id,actor);
 }
 @Test void draftCannotComplete() {
  locked(document("DRAFT"));
  assertThatThrownBy(() -> service.complete(actor,id)).isInstanceOf(BusinessException.class);
  verifyNoInteractions(inventory);
 }
 @Test void confirmedNeedsReasonToCancelAndCannotBeEdited() {
  var d=document("CONFIRMED");locked(d);when(repository.save(d)).thenReturn(d);
  assertThatThrownBy(() -> service.cancel(actor,id)).isInstanceOf(BusinessException.class);
  assertThat(service.cancel(actor,id,"Không xuất nữa").getStatus()).isEqualTo("CANCELLED");
  d.setStatus("CONFIRMED");
  assertThatThrownBy(() -> service.update(actor,id, new GoodsIssueRequest())).isInstanceOf(BusinessException.class);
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
  assertThatThrownBy(() -> service.update(actor,id,GoodsIssueRequest.builder().storeId(UUID.randomUUID()).build())).isInstanceOf(BusinessException.class);
  verify(repository,never()).save(any());
 }
 @Test void createGeneratesCodeAndCreator() {
  when(access.require(actor,store,"EXPORT_RECEIPT_CREATE")).thenReturn(store);
  when(suppliers.existsById(supplier)).thenReturn(true);
  when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
  var result=service.create(actor,GoodsIssueRequest.builder().storeId(store).supplierId(supplier) .issueType("DAMAGED").build());
  assertThat(result.getIssueCode()).matches("EXP-[0-9]{8}-[a-f0-9]{32}");
  assertThat(result.getIssuedBy()).isEqualTo(actor);
  assertThat(result.getStatus()).isEqualTo("DRAFT");
 }
 @Test void itemVariantMustBelongToProduct() {
  locked(document("DRAFT"));
  when(variants.findById(variant)).thenReturn(Optional.of(ProductVariant.builder().id(variant).productId(UUID.randomUUID()).build()));
  assertThatThrownBy(() -> service.addItem(actor,id,GoodsIssueItemRequest.builder().productId(product).productVariantId(variant).quantity(2).sourceChannel("ONLINE") .build())).isInstanceOf(BusinessException.class);
  verify(items,never()).save(any());
 }

 @Test void submitRequiresItemsAndDoesNotTouchStock() {
  var d=document("DRAFT");locked(d);
  when(suppliers.existsById(supplier)).thenReturn(true);
  when(items.findAllByIssueIdOrderByCreatedAtAsc(id)).thenReturn(List.of());
  assertThatThrownBy(() -> service.submit(actor,id)).isInstanceOf(BusinessException.class);
  assertThat(d.getStatus()).isEqualTo("DRAFT");
  verifyNoInteractions(inventory);
  verifyNoInteractions(notificationIntents);
 }
 @Test void submitTransitionsWithoutStockMutation() {
  var d=document("DRAFT");d.setIssueCode("PX000123");locked(d);validItems();when(repository.save(d)).thenReturn(d);
  assertThat(service.submit(actor,id).getStatus()).isEqualTo("PENDING_CONFIRMATION");
  verifyNoInteractions(inventory);
  verify(notificationIntents).publish(argThat(intent -> intent.action() == NotificationIntent.Action.SUBMITTED
      && intent.workflow() == NotificationIntent.Workflow.EXPORT_RECEIPT
      && intent.actorUserId().equals(actor) && intent.storeId().equals(store)));
 }
 @Test void completionNotifiesCreatorAndApprover() {
  UUID creator=UUID.randomUUID(), approver=UUID.randomUUID();
  var d=document("CONFIRMED");d.setIssuedBy(creator);d.setApprovedBy(approver);d.setIssueCode("DOC000123");locked(d);validItems();when(repository.save(d)).thenReturn(d);
  service.complete(actor,id);
  verify(notificationIntents).publish(argThat(intent -> intent.action() == NotificationIntent.Action.COMPLETED
      && intent.workflow() == NotificationIntent.Workflow.EXPORT_RECEIPT
      && creator.equals(intent.creatorUserId()) && approver.equals(intent.approverUserId())
      && "CONFIRMED".equals(intent.previousStatus())));
 }
 @Test void cancellationNotifiesWithPreviousStatus() {
  var d=document("PENDING_CONFIRMATION");d.setIssuedBy(UUID.randomUUID());d.setIssueCode("DOC000123");locked(d);when(repository.save(d)).thenReturn(d);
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
  when(access.require(actor,store,"EXPORT_RECEIPT_CREATE")).thenThrow(BusinessException.forbidden("denied"));
  assertThatThrownBy(() -> service.create(actor,GoodsIssueRequest.builder().storeId(store).build())).isInstanceOf(BusinessException.class);
  verify(repository,never()).save(any());
 }
 @Test void inventoryFailureDoesNotMarkReceiptCompleted() {
  var d=document("CONFIRMED");locked(d);validItems();
  doThrow(BusinessException.invalidState("stock failure")).when(inventory).exportChannel(store,variant,2,"ONLINE","DAMAGED",id,actor);
  assertThatThrownBy(() -> service.complete(actor,id)).isInstanceOf(BusinessException.class);
  assertThat(d.getStatus()).isEqualTo("CONFIRMED");
  assertThat(d.getCompletedAt()).isNull();
  verify(repository,never()).save(any());
 }

 @Test void otherRequiresReason() {
  assertThatThrownBy(() -> service.create(actor,GoodsIssueRequest.builder().storeId(store).issueType("OTHER").build())).isInstanceOf(BusinessException.class);
  verify(repository,never()).save(any());
 }
 @Test void returnRequiresSupplier() {
  assertThatThrownBy(() -> service.create(actor,GoodsIssueRequest.builder().storeId(store).issueType("RETURN_TO_SUPPLIER").build())).isInstanceOf(BusinessException.class);
  verify(repository,never()).save(any());
 }
 @Test void transferRejectsWrongSourceWhenAddingItem() {
  var d=document("DRAFT");d.setIssueType("ONLINE_TO_OFFLINE");locked(d);
  assertThatThrownBy(() -> service.addItem(actor,id,GoodsIssueItemRequest.builder().productId(product).productVariantId(variant).quantity(1).sourceChannel("OFFLINE").build())).isInstanceOf(BusinessException.class);
  verify(items,never()).save(any());
 }

 @Test void pendingHeaderCanBeEditedWithoutChangingCreatorOrCode() {
  var d=document("PENDING_CONFIRMATION");d.setIssueCode("ORIGINAL");d.setIssuedBy(actor);locked(d);
  when(suppliers.existsById(supplier)).thenReturn(true);
  when(repository.save(d)).thenReturn(d);
  var result=service.update(actor,id,GoodsIssueRequest.builder().storeId(store).supplierId(supplier).note("updated") .issueType("DAMAGED").build());
  assertThat(result.getNote()).isEqualTo("updated");
  assertThat(result.getIssueCode()).isEqualTo("ORIGINAL");
  assertThat(result.getIssuedBy()).isEqualTo(actor);
  assertThat(result.getStatus()).isEqualTo("PENDING_CONFIRMATION");
 }
 @Test void updateRejectsUnauthorizedRequestedStoreBeforeImmutableCheck() {
  locked(document("DRAFT"));UUID other=UUID.randomUUID();
  when(access.require(actor,store,"EXPORT_RECEIPT_UPDATE")).thenReturn(store);
  var failure=BusinessException.forbidden("denied");
  when(access.require(actor,other,"EXPORT_RECEIPT_UPDATE")).thenThrow(failure);
  assertThatThrownBy(() -> service.update(actor,id,GoodsIssueRequest.builder().storeId(other).build())).isSameAs(failure);
 }
 @Test void invalidListEnumsAreRejectedBeforeQuery() {
  when(access.require(actor,store,"EXPORT_RECEIPT_VIEW")).thenReturn(store);
  var page=org.springframework.data.domain.PageRequest.of(0,20);
  assertThatThrownBy(() -> service.getList(actor,null,store,null,"UNKNOWN",null,null,null,page)).isInstanceOf(BusinessException.class);
  assertThatThrownBy(() -> service.getList(actor,null,store,null,null,"UNKNOWN",null,null,page)).isInstanceOf(BusinessException.class);
  verifyNoInteractions(repository);
 }
 @Test void dateFilterIncludesWholeToDateUsingExclusiveNextMidnight() {
  when(access.require(actor,store,"EXPORT_RECEIPT_VIEW")).thenReturn(store);
  var page=org.springframework.data.domain.PageRequest.of(0,20);
  var day=java.time.LocalDate.of(2026,10,6);
  when(repository.search("",store,null,"","",day.atStartOfDay(),day.plusDays(1).atStartOfDay(),page))
      .thenReturn(org.springframework.data.domain.Page.empty());
  service.getList(actor,"",store,null,"","",day,day,page);
  verify(repository).search("",store,null,"","",day.atStartOfDay(),day.plusDays(1).atStartOfDay(),page);
 }
}
