import { BrowserRouter, Route, Routes } from "react-router-dom";

import AdminLayout from "./components/admin/AdminLayout";
import AdminOnlyRoute from "./components/admin/AdminOnlyRoute";
import AdminPermissionRoute from "./components/admin/AdminPermissionRoute";
import AdminProtectedRoute from "./components/admin/AdminProtectedRoute";
import RoleManagement from "./components/admin/RoleManagement";
import { AdminAuthProvider } from "./contexts/AdminAuthContext";
import { RealtimeProvider } from "./realtime/RealtimeContext";
import { NotificationProvider } from "./features/notifications/NotificationContext";

import CustomerLayout from "./components/customer/CustomerLayout";
import AdminDashboard from "./pages/admin/AdminDashboard";
import AdminLogin from "./pages/admin/AdminLogin";
import AdminForgotPassword from "./pages/admin/AdminForgotPassword";
import AuthorizationSettings from "./pages/admin/AuthorizationSettings";
import CustomerManagement from "./pages/admin/CustomerManagement";
import EmployeeManagement from "./pages/admin/EmployeeManagement";
import DepartmentManagement from "./pages/admin/DepartmentManagement";
import PositionManagement from "./pages/admin/PositionManagement";
import StoreManagement from "./pages/admin/StoreManagement";
import ExportReceiptManagement from "./pages/admin/ExportReceiptManagement";
import ImportReceiptManagement from "./pages/admin/ImportReceiptManagement";
import InventoryManagement from "./pages/admin/InventoryManagement";
import AuditLogManagement from "./pages/admin/AuditLogManagement";
import ReviewManagement from "./pages/admin/ReviewManagement";
import ReturnManagement from "./pages/admin/ReturnManagement";
import StockTransferManagement from "./pages/admin/StockTransferManagement";
import StocktakeManagement from "./pages/admin/stocktake/StocktakeManagement";
import StocktakeDetail from "./pages/admin/stocktake/StocktakeDetail";
import FlashSaleManagement from "./pages/admin/FlashSaleManagement";
import VoucherCampaignManagement from "./pages/admin/VoucherCampaignManagement";
import OrderManagement from "./pages/admin/OrderManagement";
import OfflineOrderPos from "./pages/admin/OfflineOrderPos";
import SupportChatManagement from "./pages/admin/SupportChatManagement";
import BrandManagement from "./pages/admin/ProductItem/BrandManagement";
import CategoryManagement from "./pages/admin/ProductItem/CategoryManagement";
import CollectionManagement from "./pages/admin/ProductItem/CollectionManagement";
import ProductManagement from "./pages/admin/ProductItem/ProductManagement";
import TagManagement from "./pages/admin/ProductItem/TagManagement";
import VariantManagement from "./pages/admin/ProductItem/VariantManagement";
import ProfileAdmin from "./pages/admin/ProfileAdmin";
import PromotionManagement from "./pages/admin/PromotionManagement";
import StatisticsManagement from "./pages/admin/StatisticsManagement";
import SupplierManagement from "./pages/admin/SupplierManagement";
import NotFound from "./pages/common/NotFound";
import BrandPage from "./pages/customer/BrandPage";
import CollectionPage from "./pages/customer/CollectionPage";
import CustomerHome from "./pages/customer/CustomerHome";
import CustomerLogin from "./pages/customer/CustomerLogin";
import CustomerRegister from "./pages/customer/CustomerRegister";
import ProductPage from "./pages/customer/ProductPage";
import PromotionPage from "./pages/customer/PromotionPage";

import CustomerProfilePage from "./pages/customer/CustomerProfilePage";
import CartPage from "./pages/customer/CartPage";
import MyOrdersPage from "./pages/customer/MyOrdersPage";
import CheckoutPage from "./pages/customer/CheckoutPage";
import ProductDetail from "./pages/customer/ProductDetail";
import PaymentResultPage from "./pages/customer/PaymentResultPage";
import VoucherWalletPage from "./pages/customer/VoucherWalletPage";
import WishlistPage from "./pages/customer/WishlistPage";
import OrderDetailPage from "./pages/customer/OrderDetailPage";
import CollectionDetailPage from "./pages/customer/CollectionDetailPage";
import BrandDetail from "./pages/customer/BrandDetail";
import StorePage from "./pages/customer/StorePage";
import AboutPage from "./pages/customer/AboutPage";
import CareersPage from "./pages/customer/CareersPage";
import CareerDetailPage from "./pages/customer/CareerDetailPage";
import RecruitmentLayout from "./pages/admin/recruitment/RecruitmentLayout";
import RecruitmentDashboard from "./pages/admin/recruitment/RecruitmentDashboard";
import CampaignList from "./pages/admin/recruitment/CampaignList";
import CampaignDetail from "./pages/admin/recruitment/CampaignDetail";
import PositionDetail from "./pages/admin/recruitment/PositionDetail";
import CandidateList from "./pages/admin/recruitment/CandidateList";
import CandidateDetail from "./pages/admin/recruitment/CandidateDetail";
import ApplicationList from "./pages/admin/recruitment/ApplicationList";
import ApplicationDetail from "./pages/admin/recruitment/ApplicationDetail";
import EvaluationPage from "./pages/admin/recruitment/EvaluationPage";
import InterviewList from "./pages/admin/recruitment/InterviewList";
import OfferList from "./pages/admin/recruitment/OfferList";
import TemplateList from "./pages/admin/recruitment/TemplateList";
import EmailTemplateList from "./pages/admin/recruitment/EmailTemplateList";
import MyReviewsPage from "./pages/customer/MyReviewsPage";
import AttendanceLayout from "./pages/admin/attendance/AttendanceLayout";
import AttendanceDashboard from "./pages/admin/attendance/AttendanceDashboard";
import AttendanceRecords from "./pages/admin/attendance/AttendanceRecords";
import AttendanceRequests from "./pages/admin/attendance/AttendanceRequests";
import AttendanceSettings from "./pages/admin/attendance/AttendanceSettings";
import ShiftSchedule from "./pages/admin/attendance/ShiftSchedule";
import ShiftSwaps from "./pages/admin/attendance/ShiftSwaps";
import MyAttendance from "./pages/admin/me/MyAttendance";
import MyPayslips from "./pages/admin/me/MyPayslips";
import MyTasks from "./pages/admin/me/MyTasks";
import RefundManagement from "./pages/admin/RefundManagement";
import TaskDetail from "./pages/admin/task/TaskDetail";
import TaskManagement from "./pages/admin/task/TaskManagement";
import MarketingCampaignManagement from "./pages/admin/marketing/MarketingCampaignManagement";
import MarketingCampaignDetail from "./pages/admin/marketing/MarketingCampaignDetail";
import StorefrontContentManagement from "./pages/admin/content/StorefrontContentManagement";
import BlogPage from "./pages/customer/BlogPage";
import ArticlePage from "./pages/customer/ArticlePage";
import UnsubscribePage from "./pages/customer/UnsubscribePage";
import MyShifts from "./pages/admin/me/MyShifts";
import PayrollLayout from "./pages/admin/payroll/PayrollLayout";
import PayrollDashboard from "./pages/admin/payroll/PayrollDashboard";
import PayrollPeriods from "./pages/admin/payroll/PayrollPeriods";
import PayrollPeriodDetail from "./pages/admin/payroll/PayrollPeriodDetail";
import SalaryList from "./pages/admin/payroll/SalaryList";
import SalaryDetail from "./pages/admin/payroll/SalaryDetail";
import PayrollReports from "./pages/admin/payroll/PayrollReports";
import PayrollSettings from "./pages/admin/payroll/PayrollSettings";

const MARKETING_PERMISSIONS = ["MARKETING_CAMPAIGN_VIEW", "MARKETING_CAMPAIGN_MANAGE", "MARKETING_CAMPAIGN_APPROVE"];
const CONTENT_PERMISSIONS = ["CONTENT_VIEW", "CONTENT_MANAGE", "CONTENT_PUBLISH"];

function App() {
  return (
    <BrowserRouter>
      <AdminAuthProvider>
        <RealtimeProvider>
          <NotificationProvider>
            <Routes>

        <Route path="/" element={<CustomerLayout />}>
          <Route index element={<CustomerHome />} />
          <Route path="products" element={<ProductPage />} />
          <Route path="promotions" element={<PromotionPage />} />
          <Route path="collections" element={<CollectionPage />} />
          <Route path="brand" element={<BrandPage />} />
          <Route path="profile" element={<CustomerProfilePage />} />
          <Route path="carts" element={<CartPage/>} />
          <Route path="orders" element={<MyOrdersPage/>} />
          <Route path="vouchers" element={<VoucherWalletPage />} />
          <Route path="reviews" element={<MyReviewsPage />} />
          <Route path="wishlist" element={<WishlistPage />} />
          <Route path="checkout" element={<CheckoutPage />} />
          <Route path="productdetail" element={<ProductDetail />} />
          <Route path="orderdetail" element={<OrderDetailPage />} />
          <Route path="payment/result" element={<PaymentResultPage />} />
          <Route path="collectiondetail" element={<CollectionDetailPage />} />
          <Route path="branddetail" element={<BrandDetail />} />
          <Route path="stores" element={<StorePage />} />
          <Route path="about" element={<AboutPage />} />
          <Route path="blog" element={<BlogPage />} />
          <Route path="blog/:slug" element={<ArticlePage />} />
          <Route path="careers" element={<CareersPage />} />
          <Route path="careers/:code" element={<CareerDetailPage />} />
          <Route path="unsubscribe" element={<UnsubscribePage />} />
        </Route>

        <Route path="/adminlogin" element={<AdminLogin />} />
        <Route path="/admin/forgot-password" element={<AdminForgotPassword />} />
      
        

        {/* Các trang ở admin */}
        <Route
          path="/admin"
          element={
            <AdminProtectedRoute>
              <AdminLayout />
            </AdminProtectedRoute>
          }
        >
          <Route index element={<AdminPermissionRoute permission="DASHBOARD_VIEW"><AdminDashboard /></AdminPermissionRoute>} />
          <Route path="employees" element={<AdminPermissionRoute permission="USER_VIEW"><EmployeeManagement /></AdminPermissionRoute>} />
          <Route path="departments" element={<AdminPermissionRoute permission="DEPARTMENT_VIEW"><DepartmentManagement /></AdminPermissionRoute>} />
          <Route path="positions" element={<AdminPermissionRoute permission="POSITION_VIEW"><PositionManagement /></AdminPermissionRoute>} />
          <Route path="recruitment" element={<AdminPermissionRoute permission="RECRUITMENT_VIEW"><RecruitmentLayout /></AdminPermissionRoute>}>
            <Route index element={<RecruitmentDashboard />} />
            <Route path="campaigns" element={<CampaignList />} />
            <Route path="campaigns/:id" element={<CampaignDetail />} />
            <Route path="positions/:id" element={<PositionDetail />} />
            <Route path="candidates" element={<CandidateList />} />
            <Route path="candidates/:id" element={<CandidateDetail />} />
            <Route path="applications" element={<ApplicationList />} />
            <Route path="applications/:id" element={<ApplicationDetail />} />
            <Route path="applications/:id/evaluate/:stageId" element={<EvaluationPage />} />
            <Route path="interviews" element={<InterviewList />} />
            <Route path="offers" element={<OfferList />} />
            <Route path="templates" element={<TemplateList />} />
            <Route path="email-templates" element={<EmailTemplateList />} />
          </Route>
          <Route path="attendance" element={<AdminPermissionRoute permission="ATTENDANCE_VIEW"><AttendanceLayout /></AdminPermissionRoute>}>
            <Route index element={<AttendanceDashboard />} />
            <Route path="schedule" element={<ShiftSchedule />} />
            <Route path="swaps" element={<ShiftSwaps />} />
            <Route path="records" element={<AttendanceRecords />} />
            <Route path="requests" element={<AttendanceRequests />} />
            <Route path="settings" element={<AttendanceSettings />} />
          </Route>
          <Route path="me/attendance" element={<MyAttendance />} />
          <Route path="me/shifts" element={<MyShifts />} />
          <Route path="payroll" element={<AdminPermissionRoute permission="PAYROLL_VIEW"><PayrollLayout /></AdminPermissionRoute>}>
            <Route index element={<PayrollDashboard />} />
            <Route path="periods" element={<PayrollPeriods />} />
            <Route path="periods/:id" element={<PayrollPeriodDetail />} />
            <Route path="salaries" element={<SalaryList />} />
            <Route path="salaries/:userId" element={<SalaryDetail />} />
            <Route path="reports" element={<PayrollReports />} />
            <Route path="settings" element={<PayrollSettings />} />
          </Route>
          <Route path="me/payslips" element={<MyPayslips />} />
          <Route path="me/tasks" element={<MyTasks />} />
          <Route path="me/tasks/:id" element={<TaskDetail />} />
          <Route path="tasks" element={<AdminPermissionRoute permission={["TASK_VIEW", "TASK_ASSIGN"]}><TaskManagement /></AdminPermissionRoute>} />
          <Route path="marketing/campaigns" element={<AdminPermissionRoute permission={MARKETING_PERMISSIONS}><MarketingCampaignManagement /></AdminPermissionRoute>} />
          <Route path="marketing/campaigns/:id" element={<AdminPermissionRoute permission={MARKETING_PERMISSIONS}><MarketingCampaignDetail /></AdminPermissionRoute>} />
          <Route path="content" element={<AdminPermissionRoute permission={CONTENT_PERMISSIONS}><StorefrontContentManagement /></AdminPermissionRoute>} />
          <Route path="stores" element={<AdminOnlyRoute><AdminPermissionRoute permission="STORE_VIEW"><StoreManagement /></AdminPermissionRoute></AdminOnlyRoute>} />
          <Route path="customers" element={<AdminPermissionRoute permission="CUSTOMER_VIEW"><CustomerManagement /></AdminPermissionRoute>} />
          <Route path="orders" element={<AdminPermissionRoute permission="ORDER_VIEW"><OrderManagement /></AdminPermissionRoute>} />
          <Route path="orders/pos" element={<AdminPermissionRoute permission="ORDER_CREATE"><OfflineOrderPos /></AdminPermissionRoute>} />
          <Route path="support" element={<AdminPermissionRoute permission="ORDER_SUPPORT_CHAT"><SupportChatManagement /></AdminPermissionRoute>} />
          <Route path="imports" element={<AdminPermissionRoute permission="IMPORT_RECEIPT_VIEW"><ImportReceiptManagement /></AdminPermissionRoute>} />
          <Route path="exports" element={<AdminPermissionRoute permission="EXPORT_RECEIPT_VIEW"><ExportReceiptManagement /></AdminPermissionRoute>} />
          <Route path="statistics" element={<AdminPermissionRoute permission="STATISTICS_VIEW"><StatisticsManagement/></AdminPermissionRoute>} />
          <Route path="suppliers" element={<AdminPermissionRoute permission="SUPPLIER_VIEW"><SupplierManagement/></AdminPermissionRoute>} />
      
          <Route path="roles" element={<AdminPermissionRoute permission="ROLE_VIEW"><RoleManagement/></AdminPermissionRoute>} />
          <Route path="settings" element={<AdminOnlyRoute><AdminPermissionRoute permission="SETTINGS_MANAGE"><AuthorizationSettings /></AdminPermissionRoute></AdminOnlyRoute>} />
          <Route path="promotions" element={<AdminPermissionRoute permission="PROMOTION_VIEW"><PromotionManagement/></AdminPermissionRoute>} />
          <Route path="brands" element={<AdminPermissionRoute permission="BRAND_VIEW"><BrandManagement/></AdminPermissionRoute>} />
          <Route path="collections" element={<AdminPermissionRoute permission="COLLECTION_VIEW"><CollectionManagement/></AdminPermissionRoute>} />
          <Route path="categories" element={<AdminPermissionRoute permission="CATEGORY_VIEW"><CategoryManagement/></AdminPermissionRoute>} />
          <Route path="product-tags" element={<AdminPermissionRoute permission="TAG_VIEW"><TagManagement/></AdminPermissionRoute>} />
          <Route path="products" element={<AdminPermissionRoute permission="PRODUCT_VIEW"><ProductManagement/></AdminPermissionRoute>} />
          <Route path="product-variants" element={<AdminPermissionRoute permission="PRODUCT_VARIANT_VIEW"><VariantManagement/></AdminPermissionRoute>} />
          <Route path="inventory" element={<AdminPermissionRoute permission="INVENTORY_VIEW"><InventoryManagement/></AdminPermissionRoute>} />
          <Route path="logs" element={<AdminPermissionRoute permission="LOG_VIEW"><AuditLogManagement /></AdminPermissionRoute>} />
          <Route path="reviews" element={<AdminPermissionRoute permission="REVIEW_VIEW"><ReviewManagement /></AdminPermissionRoute>} />
          <Route path="returns" element={<AdminPermissionRoute permission="RETURN_VIEW"><ReturnManagement /></AdminPermissionRoute>} />
          <Route path="refunds" element={<AdminPermissionRoute permission="REFUND_MANAGE"><RefundManagement /></AdminPermissionRoute>} />
          <Route path="transfers" element={<AdminPermissionRoute permission="TRANSFER_VIEW"><StockTransferManagement /></AdminPermissionRoute>} />
          <Route path="stocktakes" element={<AdminPermissionRoute permission="STOCKTAKE_VIEW"><StocktakeManagement /></AdminPermissionRoute>} />
          <Route path="stocktakes/:id" element={<AdminPermissionRoute permission="STOCKTAKE_VIEW"><StocktakeDetail /></AdminPermissionRoute>} />
          <Route path="flash-sales" element={<AdminPermissionRoute permission="PROMOTION_VIEW"><FlashSaleManagement /></AdminPermissionRoute>} />
          <Route path="voucher-campaigns" element={<AdminPermissionRoute permission="PROMOTION_VIEW"><VoucherCampaignManagement /></AdminPermissionRoute>} />
          <Route path="profile" element={<ProfileAdmin />} />

          
        </Route>


        <Route path="/customerlogin" element={<CustomerLogin />} />
        <Route path="/customerregister" element={<CustomerRegister />} />
        

        {/* 404 */}
        <Route path="*" element={<NotFound />} />

            </Routes>
          </NotificationProvider>
        </RealtimeProvider>
      </AdminAuthProvider>
    </BrowserRouter>
  );
}

export default App;
