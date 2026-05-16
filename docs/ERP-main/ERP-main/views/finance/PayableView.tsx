
import React, { useState } from 'react';

const PayableView: React.FC = () => {
  const [showModal, setShowModal] = useState(false);
  const [selectedInvoices, setSelectedInvoices] = useState<number[]>([]);

  const payables = [
    { id: 1, supplier: '苹果中国有限公司', orderNo: 'CG2024032001', amount: 45000, paid: 10000, date: '2024-03-20', status: '部分支付', aging: 5 },
    { id: 2, supplier: '华为终端有限公司', orderNo: 'CG2024031502', amount: 125000, paid: 0, date: '2024-03-15', status: '未支付', aging: 10 },
    { id: 3, supplier: '联想北京销售部', orderNo: 'CG2024031005', amount: 32000, paid: 32000, date: '2024-03-10', status: '已支付', aging: 15 },
  ];

  const totalUnpaid = payables.reduce((acc, curr) => acc + (curr.amount - curr.paid), 0);

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">应付账款 (AP)</h1>
          <p className="text-gray-500 text-sm">管理采购产生的负债，优化供应商资金往来。</p>
        </div>
        <button 
          onClick={() => setShowModal(true)}
          className="bg-blue-600 hover:bg-blue-700 text-white px-5 py-2.5 rounded-xl font-bold flex items-center shadow-lg transition-all active:scale-95"
        >
          <i className="fa-solid fa-money-check-dollar mr-2"></i> 登记付款
        </button>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div className="bg-white p-6 rounded-2xl shadow-sm border border-gray-100">
           <p className="text-gray-400 text-xs font-bold uppercase mb-2">待支付总额</p>
           <h3 className="text-3xl font-black text-red-600">¥ {totalUnpaid.toLocaleString()}</h3>
        </div>
        <div className="bg-white p-6 rounded-2xl shadow-sm border border-gray-100">
           <p className="text-gray-400 text-xs font-bold uppercase mb-2">本月已付</p>
           <h3 className="text-3xl font-black text-green-600">¥ 42,000</h3>
        </div>
        <div className="bg-white p-6 rounded-2xl shadow-sm border border-gray-100">
           <p className="text-gray-400 text-xs font-bold uppercase mb-2">30天以上账龄</p>
           <h3 className="text-3xl font-black text-gray-800">¥ 0</h3>
        </div>
      </div>

      <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
        <div className="p-6 border-b border-gray-100 flex flex-col md:flex-row md:items-center justify-between gap-4">
           <div className="flex space-x-2">
              <input type="text" placeholder="供应商名称..." className="px-4 py-2 bg-gray-50 border border-gray-200 rounded-lg text-sm" />
              <select className="px-4 py-2 bg-gray-50 border border-gray-200 rounded-lg text-sm">
                 <option>全部状态</option>
                 <option>未支付</option>
                 <option>部分支付</option>
              </select>
           </div>
           <button className="text-blue-600 text-xs font-bold uppercase hover:underline">账龄明细分析表 <i className="fa-solid fa-chevron-right ml-1"></i></button>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-gray-50 text-gray-500 font-bold uppercase">
              <tr>
                <th className="px-6 py-4 w-10">
                   <input type="checkbox" className="rounded" />
                </th>
                <th className="px-6 py-4">供应商/来源单号</th>
                <th className="px-6 py-4">账账金额</th>
                <th className="px-6 py-4">已付金额</th>
                <th className="px-6 py-4">待付余额</th>
                <th className="px-6 py-4">账龄</th>
                <th className="px-6 py-4">状态</th>
                <th className="px-6 py-4 text-right">操作</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {payables.map(row => (
                <tr key={row.id} className="hover:bg-gray-50 transition-colors">
                  <td className="px-6 py-4">
                    <input type="checkbox" className="rounded" />
                  </td>
                  <td className="px-6 py-4">
                    <div className="font-bold text-gray-800">{row.supplier}</div>
                    <div className="text-xs text-gray-400 font-mono">{row.orderNo}</div>
                  </td>
                  <td className="px-6 py-4 font-bold">¥ {row.amount.toLocaleString()}</td>
                  <td className="px-6 py-4 text-green-600 font-medium">¥ {row.paid.toLocaleString()}</td>
                  <td className="px-6 py-4 text-red-600 font-black">¥ {(row.amount - row.paid).toLocaleString()}</td>
                  <td className="px-6 py-4">
                    <span className={`px-2 py-0.5 rounded-full text-[10px] font-bold ${row.aging > 7 ? 'bg-red-100 text-red-600' : 'bg-gray-100 text-gray-600'}`}>
                       {row.aging} 天
                    </span>
                  </td>
                  <td className="px-6 py-4">
                    <span className={`px-2 py-1 rounded-full text-[10px] font-bold uppercase ${
                      row.status === '已支付' ? 'bg-green-100 text-green-700' :
                      row.status === '部分支付' ? 'bg-yellow-100 text-yellow-700' : 'bg-red-100 text-red-700'
                    }`}>
                      {row.status}
                    </span>
                  </td>
                  <td className="px-6 py-4 text-right">
                    <button className="text-blue-600 hover:underline font-bold text-xs">详情</button>
                    {row.status !== '已支付' && <button className="ml-3 text-green-600 hover:underline font-bold text-xs">付款</button>}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* Payment Modal */}
      {showModal && (
        <div className="fixed inset-0 z-[100] flex items-center justify-center p-4">
           <div className="absolute inset-0 bg-black/50 backdrop-blur-sm" onClick={() => setShowModal(false)}></div>
           <div className="bg-white rounded-3xl shadow-2xl w-full max-w-lg relative animate-in zoom-in-95 duration-200 overflow-hidden">
              <div className="p-6 bg-blue-600 text-white flex justify-between items-center">
                 <h3 className="text-xl font-bold">登记付款支出</h3>
                 <button onClick={() => setShowModal(false)}><i className="fa-solid fa-xmark"></i></button>
              </div>
              <div className="p-8 space-y-6">
                 <div>
                    <label className="block text-sm font-bold text-gray-700 mb-2">付款供应商</label>
                    <select className="w-full px-4 py-3 bg-gray-50 border border-gray-200 rounded-xl outline-none focus:ring-2 focus:ring-blue-500">
                       <option>请选择供应商...</option>
                       <option>苹果中国有限公司</option>
                       <option>华为终端有限公司</option>
                    </select>
                 </div>
                 <div className="grid grid-cols-2 gap-4">
                    <div>
                       <label className="block text-sm font-bold text-gray-700 mb-2">本次付款金额</label>
                       <input type="number" placeholder="¥ 0.00" className="w-full px-4 py-3 bg-gray-50 border border-gray-200 rounded-xl outline-none focus:ring-2 focus:ring-blue-500" />
                    </div>
                    <div>
                       <label className="block text-sm font-bold text-gray-700 mb-2">付款方式</label>
                       <select className="w-full px-4 py-3 bg-gray-50 border border-gray-200 rounded-xl outline-none focus:ring-2 focus:ring-blue-500">
                          <option>银行转账</option>
                          <option>支付宝</option>
                          <option>微信支付</option>
                          <option>现金</option>
                       </select>
                    </div>
                 </div>
                 <div>
                    <label className="block text-sm font-bold text-gray-700 mb-2">上传付款凭证</label>
                    <div className="border-2 border-dashed border-gray-200 rounded-xl p-8 flex flex-col items-center justify-center text-gray-400 hover:border-blue-500 hover:text-blue-500 transition-all cursor-pointer">
                       <i className="fa-solid fa-cloud-arrow-up text-3xl mb-2"></i>
                       <span className="text-sm font-medium">点击或拖拽上传汇款单</span>
                    </div>
                 </div>
                 <button className="w-full py-4 bg-blue-600 text-white font-black rounded-2xl shadow-xl shadow-blue-500/30 hover:bg-blue-700 active:scale-95 transition-all">
                    确认登记并审核
                 </button>
              </div>
           </div>
        </div>
      )}
    </div>
  );
};

export default PayableView;
