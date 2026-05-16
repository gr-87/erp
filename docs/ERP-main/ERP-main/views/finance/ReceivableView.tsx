
import React from 'react';

const ReceivableView: React.FC = () => {
  const receivables = [
    { id: 1, customer: '字节跳动采购部', orderNo: 'XS2024032101', amount: 120000, received: 0, date: '2024-03-21', aging: 1, status: '未收' },
    { id: 2, customer: '美团商户中心', orderNo: 'XS2024031805', amount: 55000, received: 55000, date: '2024-03-18', aging: 4, status: '已收' },
    { id: 3, customer: '京东零售事业部', orderNo: 'XS2024030110', amount: 88000, received: 30000, date: '2024-03-01', aging: 21, status: '部分收' },
  ];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">应收账款 (AR)</h1>
          <p className="text-gray-500 text-sm">监控销售回款情况，加速资金周转。</p>
        </div>
        <div className="flex space-x-2">
           <button className="bg-white border border-gray-200 text-gray-600 px-5 py-2.5 rounded-xl font-bold flex items-center hover:bg-gray-50 transition-all">
             <i className="fa-solid fa-bullhorn mr-2"></i> 批量催收
           </button>
           <button className="bg-indigo-600 hover:bg-indigo-700 text-white px-5 py-2.5 rounded-xl font-bold flex items-center shadow-lg transition-all active:scale-95">
             <i className="fa-solid fa-hand-holding-dollar mr-2"></i> 登记收款
           </button>
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-4 gap-6">
        <div className="bg-white p-6 rounded-2xl shadow-sm border border-gray-100 border-t-4 border-t-indigo-500">
           <p className="text-gray-400 text-xs font-bold uppercase mb-1">待回款总额</p>
           <h3 className="text-2xl font-black text-indigo-600">¥ 178,000</h3>
        </div>
        <div className="bg-white p-6 rounded-2xl shadow-sm border border-gray-100">
           <p className="text-gray-400 text-xs font-bold uppercase mb-1">平均账期 (DSO)</p>
           <h3 className="text-2xl font-black text-gray-800">12.5 天</h3>
        </div>
        <div className="bg-white p-6 rounded-2xl shadow-sm border border-gray-100">
           <p className="text-gray-400 text-xs font-bold uppercase mb-1">超期预警数</p>
           <h3 className="text-2xl font-black text-red-600">3 笔</h3>
        </div>
        <div className="bg-white p-6 rounded-2xl shadow-sm border border-gray-100">
           <p className="text-gray-400 text-xs font-bold uppercase mb-1">本月回收率</p>
           <h3 className="text-2xl font-black text-green-600">85.4%</h3>
        </div>
      </div>

      <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
        <div className="p-6 bg-gray-50 border-b border-gray-100 flex items-center justify-between">
           <h3 className="font-bold text-gray-800">应收列表</h3>
           <div className="flex items-center space-x-4">
              <span className="flex items-center text-xs text-gray-500"><span className="w-2 h-2 rounded-full bg-red-500 mr-2"></span> 超期 (15天+)</span>
              <span className="flex items-center text-xs text-gray-500"><span className="w-2 h-2 rounded-full bg-yellow-500 mr-2"></span> 即将到期</span>
           </div>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-white text-gray-400 font-bold uppercase border-b">
              <tr>
                <th className="px-6 py-4">客户/发货单号</th>
                <th className="px-6 py-4">应收金额</th>
                <th className="px-6 py-4">已收金额</th>
                <th className="px-6 py-4">未收余额</th>
                <th className="px-6 py-4">发生日期</th>
                <th className="px-6 py-4">账龄</th>
                <th className="px-6 py-4 text-right">操作</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {receivables.map(row => (
                <tr key={row.id} className={`hover:bg-gray-50 transition-colors ${row.aging > 15 ? 'bg-red-50/30' : ''}`}>
                  <td className="px-6 py-4">
                    <div className="font-bold text-gray-800">{row.customer}</div>
                    <div className="text-xs text-gray-400 font-mono">{row.orderNo}</div>
                  </td>
                  <td className="px-6 py-4 font-bold text-gray-700">¥ {row.amount.toLocaleString()}</td>
                  <td className="px-6 py-4 text-green-600">¥ {row.received.toLocaleString()}</td>
                  <td className="px-6 py-4 font-black text-indigo-600">¥ {(row.amount - row.received).toLocaleString()}</td>
                  <td className="px-6 py-4 text-gray-500">{row.date}</td>
                  <td className="px-6 py-4">
                     <div className="flex items-center">
                        <span className={`w-2 h-2 rounded-full mr-2 ${row.aging > 15 ? 'bg-red-500' : 'bg-green-500'}`}></span>
                        <span className="font-medium">{row.aging} 天</span>
                     </div>
                  </td>
                  <td className="px-6 py-4 text-right">
                    <button className="text-indigo-600 hover:underline font-bold text-xs">收款</button>
                    <button className="ml-3 text-gray-400 hover:text-gray-600 font-bold text-xs">催款记录</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};

export default ReceivableView;
