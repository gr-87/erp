
import React, { useState, useEffect } from 'react';
import { HashRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import LoginPage from './views/LoginPage';
import Dashboard from './views/Dashboard';
import UserManagementView from './views/system/UserManagementView';
import RoleManagementView from './views/system/RoleManagementView';
import MenuManagementView from './views/system/MenuManagementView';
import DeptManagementView from './views/system/DeptManagementView';
import LogManagementView from './views/system/LogManagementView';
import POSView from './views/POSView';
import RetailReturnView from './views/pos/RetailReturnView';
import ShiftManagementView from './views/pos/ShiftManagementView';
import RetailReportView from './views/pos/RetailReportView';
import StockQuery from './views/wms/StockQuery';
import InventoryCheck from './views/wms/InventoryCheck';
import StockTransfer from './views/wms/StockTransfer';
import StockFlow from './views/wms/StockFlow';
import PayableView from './views/finance/PayableView';
import ReceivableView from './views/finance/ReceivableView';
import ExpenseView from './views/finance/ExpenseView';
import FinanceReport from './views/finance/FinanceReport';
import QuotationView from './views/sale/QuotationView';
import SaleOrderView from './views/sale/SaleOrderView';
import SaleDeliveryView from './views/sale/SaleDeliveryView';
import SaleReturnView from './views/sale/SaleReturnView';
import SalesReport from './views/sale/SalesReport';
import PurchaseRequestView from './views/purchase/PurchaseRequestView';
import PurchaseOrderView from './views/purchase/PurchaseOrderView';
import PurchaseReceiptView from './views/purchase/PurchaseReceiptView';
import PurchaseReturnView from './views/purchase/PurchaseReturnView';
import PurchaseReportView from './views/purchase/PurchaseReportView';
import GoodsManagementView from './views/base/GoodsManagementView';
import SupplierManagementView from './views/base/SupplierManagementView';
import CustomerManagementView from './views/base/CustomerManagementView';
import WarehouseManagementView from './views/base/WarehouseManagementView';
import UnitManagementView from './views/base/UnitManagementView';
import Sidebar from './components/Sidebar';
import Header from './components/Header';
import AIChatDrawer from './components/AIChatDrawer';
import { UserInfo, UserStatus } from './types';

const App: React.FC = () => {
  const [isAuthenticated, setIsAuthenticated] = useState<boolean>(!!localStorage.getItem('token'));
  const [user, setUser] = useState<UserInfo | null>(null);
  const [isSidebarOpen, setSidebarOpen] = useState(true);

  useEffect(() => {
    if (isAuthenticated) {
      const storedUser = localStorage.getItem('user');
      if (storedUser) {
        setUser(JSON.parse(storedUser));
      } else {
        const mockUser: UserInfo = {
          id: 1,
          username: 'admin',
          nickname: '超级管理员',
          avatar: 'https://picsum.photos/200',
          phone: '13888888888',
          email: 'admin@example.com',
          deptName: '总部',
          deptId: 1,
          roles: ['admin'],
          permissions: ['*:*:*'],
          status: UserStatus.ENABLED,
          createTime: '2024-01-01 12:00:00'
        };
        setUser(mockUser);
        localStorage.setItem('user', JSON.stringify(mockUser));
      }
    }
  }, [isAuthenticated]);

  const handleLogin = (token: string) => {
    localStorage.setItem('token', token);
    setIsAuthenticated(true);
  };

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setIsAuthenticated(false);
    setUser(null);
  };

  const handleUpdateUser = (updatedUser: UserInfo) => {
    setUser(updatedUser);
    localStorage.setItem('user', JSON.stringify(updatedUser));
  };

  if (!isAuthenticated) {
    return <LoginPage onLogin={handleLogin} />;
  }

  return (
    <Router>
      <div className="flex h-screen bg-gray-100 overflow-hidden font-sans">
        <Sidebar isOpen={isSidebarOpen} setOpen={setSidebarOpen} />
        
        <div className="flex-1 flex flex-col min-w-0 overflow-hidden">
          <Header 
            user={user} 
            onLogout={handleLogout} 
            toggleSidebar={() => setSidebarOpen(!isSidebarOpen)} 
            onUpdateUser={handleUpdateUser}
          />
          
          <main className="flex-1 overflow-x-hidden overflow-y-auto bg-gray-50 p-6">
            <Routes>
              <Route path="/dashboard" element={<Dashboard />} />
              
              {/* 系统管理模块 */}
              <Route path="/system/user" element={<UserManagementView />} />
              <Route path="/system/role" element={<RoleManagementView />} />
              <Route path="/system/menu" element={<MenuManagementView />} />
              <Route path="/system/dept" element={<DeptManagementView />} />
              <Route path="/system/log" element={<LogManagementView />} />
              
              {/* 基础资料模块 */}
              <Route path="/base/goods" element={<GoodsManagementView />} />
              <Route path="/base/supplier" element={<SupplierManagementView />} />
              <Route path="/base/customer" element={<CustomerManagementView />} />
              <Route path="/base/warehouse" element={<WarehouseManagementView />} />
              <Route path="/base/unit" element={<UnitManagementView />} />
              
              {/* 采购管理模块 */}
              <Route path="/purchase/request" element={<PurchaseRequestView />} />
              <Route path="/purchase/order" element={<PurchaseOrderView />} />
              <Route path="/purchase/receipt" element={<PurchaseReceiptView />} />
              <Route path="/purchase/return" element={<PurchaseReturnView />} />
              <Route path="/purchase/report" element={<PurchaseReportView />} />
              
              {/* 零售管理模块 */}
              <Route path="/pos/cashier" element={<POSView />} />
              <Route path="/pos/return" element={<RetailReturnView />} />
              <Route path="/pos/shift" element={<ShiftManagementView />} />
              <Route path="/pos/report" element={<RetailReportView />} />

              {/* 销售管理模块 */}
              <Route path="/sale/quotation" element={<QuotationView />} />
              <Route path="/sale/order" element={<SaleOrderView />} />
              <Route path="/sale/delivery" element={<SaleDeliveryView />} />
              <Route path="/sale/return" element={<SaleReturnView />} />
              <Route path="/sale/report" element={<SalesReport />} />

              <Route path="/pos" element={<Navigate to="/pos/cashier" replace />} />
              
              {/* 仓库管理模块 */}
              <Route path="/wms/stock" element={<StockQuery />} />
              <Route path="/wms/inventory" element={<InventoryCheck />} />
              <Route path="/wms/transfer" element={<StockTransfer />} />
              <Route path="/wms/flow" element={<StockFlow />} />

              {/* 财务管理模块 */}
              <Route path="/finance/payable" element={<PayableView />} />
              <Route path="/finance/receivable" element={<ReceivableView />} />
              <Route path="/finance/expense" element={<ExpenseView />} />
              <Route path="/finance/report" element={<FinanceReport />} />

              <Route path="*" element={<Navigate to="/dashboard" replace />} />
            </Routes>
          </main>

          <AIChatDrawer />
        </div>
      </div>
    </Router>
  );
};

export default App;