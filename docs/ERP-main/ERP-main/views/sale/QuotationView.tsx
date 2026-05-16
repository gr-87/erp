
import React, { useState } from 'react';

const QuotationView: React.FC = () => {
  const [showAdd, setShowAdd] = useState(false);

  const quotations = [
    { id: 'BJ2024032201', customer: '腾讯科技有限公司', amount: 58000, date: '2024-03-22', expiry: '2024-04-22', status: '已确认', salesman: 'admin' },
    { id: 'BJ2024032105', customer: '阿里巴巴集团', amount: 12500, date: '2024-03-21', expiry: '2024-03-28', status: '已发送', salesman: '张三' },
    { id: 'BJ2024031502', customer: '小米通讯有限公司', amount: 33000, date: '2024-03-15', expiry: '2024-03-20', status: '已失效', salesman: '李四' },
  ];

  return (
    <div className="space-y-6 animate-in fade-in duration-500">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">销售报价</h1>
          <p className="text-gray-500 text-sm">管理潜在交易的报价方案，支持一键转订单。</p>
        </div>
        <button 
          onClick={() => setShowAdd(true)}
          className="bg-blue-600 hover:bg-blue-700 text-white px-5 py-2.5 rounded-xl font-bold flex items-center shadow-lg transition-all active:scale-95"
        >
          <i className="fa-solid fa-file-invoice-dollar mr-2"></i> 新增报价单
        </button>
      </div>

      <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
        <div className="p-6 bg-gray-50/50 border-b border-gray-100 flex gap-4">
           <input type="text" placeholder="单号/客户名" className="px-4 py-2 border border-gray-200 rounded-lg text-sm bg-white" />
           <select className="px-4 py-2 border border-gray-200 rounded-lg text-sm bg-white">
              <option>全部状态</option>
              <option>已确认</option>
              <option>已发送</option>
              <option>已失效</option>
           </select>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-white text-gray-400 font-bold uppercase border-b">
              <tr>
                <th className="px-6 py-4">单据编号</th>
                <th className="px-6 py-4">客户名称</th>
                <th className="px-6 py-4">报价金额</th>
                <th className="px-6 py-4">报价日期</th>
                <th className="px-6 py-4">有效期至</th>
                <th className="px-6 py-4">状态</th>
                <th className="px-6 py-4 text-right">操作</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {quotations.map(q => (
                <tr key={q.id} className="hover:bg-blue-50/20 transition-colors">
                  <td className="px-6 py-4 font-mono font-bold text-blue-600">{q.id}</td>
                  <td className="px-6 py-4 font-medium text-gray-800">{q.customer}</td>
                  <td className="px-6 py-4 font-black">¥ {q.amount.toLocaleString()}</td>
                  <td className="px-6 py-4 text-gray-500">{q.date}</td>
                  <td className="px-6 py-4 text-gray-500">{q.expiry}</td>
                  <td className="px-6 py-4">
                    <span className={`px-2 py-1 rounded-full text-[10px] font-bold uppercase ${
                      q.status === '已确认' ? 'bg-green-100 text-green-700' :
                      q.status === '已发送' ? 'bg-blue-100 text-blue-700' : 'bg-gray-100 text-gray-700'
                    }`}>
                      {q.status}
                    </span>
                  </td>
                  <td className="px-6 py-4 text-right">
                    <button className="text-blue-600 hover:underline font-bold text-xs">详情</button>
                    {q.status === '已确认' && <button className="ml-3 text-green-600 hover:underline font-bold text-xs">转订单</button>}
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

export default QuotationView;
