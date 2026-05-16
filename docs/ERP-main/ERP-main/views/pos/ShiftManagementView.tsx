
import React, { useState } from 'react';

const ShiftManagementView: React.FC = () => {
  const [cashActual, setCashActual] = useState(0);

  const shiftData = {
    cashier: 'admin',
    startTime: '2024-03-22 09:00',
    endTime: '2024-03-22 18:30',
    summary: [
      { type: '微信支付', amount: 8540, count: 12 },
      { type: '支付宝', amount: 6200, count: 8 },
      { type: '银行卡', amount: 3200, count: 2 },
      { type: '现金收款', amount: 1540, count: 5 },
      { type: '零售退货', amount: -450, count: 1 },
    ]
  };

  const cashSystem = 1540; // 理论现金
  const diff = cashActual - cashSystem;

  return (
    <div className="space-y-6 animate-in fade-in duration-500">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">交班盘点</h1>
          <p className="text-gray-500 text-sm">核对当前班次账款，结算营业额，确保资金安全。</p>
        </div>
        <div className="flex gap-2 text-xs font-bold">
           <span className="px-3 py-1 bg-green-100 text-green-700 rounded-full">当前状态: 营业中</span>
           <span className="px-3 py-1 bg-blue-100 text-blue-700 rounded-full">收银员: {shiftData.cashier}</span>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
         {/* Shift Statistics */}
         <div className="bg-white rounded-3xl shadow-sm border border-gray-100 overflow-hidden flex flex-col">
            <div className="p-6 bg-gray-50/50 border-b border-gray-100">
               <h3 className="font-bold text-gray-800">本班次营收摘要</h3>
               <p className="text-xs text-gray-400 mt-1">从 {shiftData.startTime} 至今</p>
            </div>
            <div className="flex-1 p-6 space-y-4">
               {shiftData.summary.map((item, idx) => (
                 <div key={idx} className="flex justify-between items-center p-4 bg-gray-50/50 rounded-2xl hover:bg-gray-100 transition-colors">
                    <div className="flex items-center gap-3">
                       <div className="w-8 h-8 rounded-lg bg-white flex items-center justify-center shadow-sm">
                          <i className={`fa-solid ${
                            item.type.includes('微信') ? 'fa-comment-dots text-green-500' :
                            item.type.includes('支付宝') ? 'fa-bolt text-blue-500' :
                            item.type.includes('现金') ? 'fa-money-bill-1 text-emerald-500' :
                            item.type.includes('银行') ? 'fa-credit-card text-gray-500' : 'fa-rotate-left text-red-500'
                          }`}></i>
                       </div>
                       <div>
                          <p className="text-sm font-bold text-gray-700">{item.type}</p>
                          <p className="text-[10px] text-gray-400">{item.count} 笔成交</p>
                       </div>
                    </div>
                    <span className={`text-sm font-black ${item.amount < 0 ? 'text-red-500' : 'text-gray-800'}`}>
                       {item.amount < 0 ? '' : '¥'} {item.amount.toLocaleString()}
                    </span>
                 </div>
               ))}
            </div>
            <div className="p-6 bg-blue-600 text-white flex justify-between items-center">
               <div>
                  <p className="text-xs opacity-70">系统累计应收总额</p>
                  <h3 className="text-3xl font-black">¥ 19,030</h3>
               </div>
               <i className="fa-solid fa-chart-line text-4xl opacity-20"></i>
            </div>
         </div>

         {/* Cash Count */}
         <div className="space-y-6">
            <div className="bg-white p-8 rounded-3xl shadow-xl border border-gray-100">
               <h3 className="font-bold text-gray-800 mb-8 flex items-center">
                  <span className="w-1.5 h-6 bg-blue-600 rounded-full mr-3"></span>
                  现金实盘登记
               </h3>
               <div className="space-y-6">
                  <div className="flex items-center justify-between p-6 bg-emerald-50 rounded-3xl border border-emerald-100">
                     <div className="text-emerald-700">
                        <p className="text-xs font-bold uppercase">系统理论现金</p>
                        <h4 className="text-2xl font-black">¥ {cashSystem.toLocaleString()}</h4>
                     </div>
                     <i className="fa-solid fa-calculator text-emerald-200 text-4xl"></i>
                  </div>
                  <div>
                     <label className="block text-sm font-bold text-gray-700 mb-2 text-center">本次交班实收现金录入</label>
                     <div className="relative">
                        <span className="absolute inset-y-0 left-0 pl-6 flex items-center text-gray-400 text-2xl font-bold">¥</span>
                        <input 
                           type="number" 
                           placeholder="0.00" 
                           className="w-full pl-12 pr-6 py-6 bg-gray-50 border-2 border-gray-100 rounded-3xl text-4xl font-black text-center text-gray-800 focus:ring-4 focus:ring-blue-100 focus:border-blue-500 outline-none transition-all"
                           onChange={(e) => setCashActual(Number(e.target.value))}
                        />
                     </div>
                  </div>
                  <div className={`p-4 rounded-2xl flex justify-between items-center transition-all ${
                    diff === 0 ? 'bg-gray-100 text-gray-500' : 
                    diff > 0 ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'
                  }`}>
                     <span className="text-xs font-bold">收银差异 (短少/长余)</span>
                     <span className="font-black">{diff > 0 ? '+' : ''} ¥ {diff.toLocaleString()}</span>
                  </div>
                  <button className="w-full py-5 bg-blue-600 text-white font-black rounded-3xl shadow-xl shadow-blue-500/20 hover:bg-blue-700 active:scale-95 transition-all">
                     确认提交并结束班次
                  </button>
               </div>
            </div>

            <div className="bg-amber-50 p-6 rounded-3xl border border-amber-100">
               <h4 className="text-amber-800 font-bold mb-3 flex items-center">
                  <i className="fa-solid fa-circle-info mr-2"></i> 温馨提示
               </h4>
               <p className="text-xs text-amber-700 leading-relaxed">
                  交班前请确保已完成当前所有正在处理的收银单据。如有现金差异，系统将自动记录并上报财务中心。交班后系统将自动退出登录并打印交班对账单。
               </p>
            </div>
         </div>
      </div>
    </div>
  );
};

export default ShiftManagementView;
