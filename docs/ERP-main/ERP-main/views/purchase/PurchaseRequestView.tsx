
import React, { useState } from 'react';

const PurchaseRequestView: React.FC = () => {
  const [view, setView] = useState<'list' | 'create'>('list');

  const requests = [
    { id: 'PR2024032201', goods: 'iPhone 15 Pro', qty: 50, date: '2024-03-22', status: '待审核', applicant: 'admin', reason: '库存低于预警线' },
    { id: 'PR2024032005', goods: 'MacBook M3', qty: 10, date: '2024-03-20', status: '已审核', applicant: '张三', reason: '大客户定制需求' },
    { id: 'PR2024031502', goods: 'AirPods 3', qty: 100, date: '2024-03-15', status: '已转订单', applicant: 'admin', reason: '促销活动备货' },
    { id: 'PR2024031004', goods: 'iPad Air', qty: 20, date: '2024-03-10', status: '已驳回', applicant: '李四', reason: '预算超支' },
  ];

  return (
    <div className="space-y-6 animate-in fade-in duration-500">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">采购申请</h1>
          <p className="text-gray-500 text-sm">各部门提交采购需求，支持多级审批与一键转订单。</p>
        </div>
        {view === 'list' && (
          <button 
            onClick={() => setView('create')}
            className="bg-blue-600 hover:bg-blue-700 text-white px-5 py-2.5 rounded-xl font-bold flex items-center shadow-lg transition-all active:scale-95"
          >
            <i className="fa-solid fa-plus mr-2"></i> 新增采购申请
          </button>
        )}
      </div>

      {view === 'list' ? (
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
           <div className="p-6 bg-gray-50/50 border-b border-gray-100 flex gap-4">
              <input type="text" placeholder="申请编号/商品名称" className="px-4 py-2 border border-gray-200 rounded-lg text-sm bg-white flex-1 max-w-sm" />
              <select className="px-4 py-2 border border-gray-200 rounded-lg text-sm bg-white">
                 <option>全部状态</option>
                 <option>待审核</option>
                 <option>已审核</option>
                 <option>已驳回</option>
                 <option>已转订单</option>
              </select>
           </div>
           <div className="overflow-x-auto">
              <table className="w-full text-left text-sm">
                 <thead className="bg-white text-gray-400 font-bold uppercase border-b">
                    <tr>
                       <th className="px-6 py-4">申请编号</th>
                       <th className="px-6 py-4">申请商品</th>
                       <th className="px-6 py-4 text-center">申请数量</th>
                       <th className="px-6 py-4">申请人/日期</th>
                       <th className="px-6 py-4">申请原因</th>
                       <th className="px-6 py-4">状态</th>
                       <th className="px-6 py-4 text-right">操作</th>
                    </tr>
                 </thead>
                 <tbody className="divide-y divide-gray-100">
                    {requests.map(req => (
                       <tr key={req.id} className="hover:bg-blue-50/20 transition-colors">
                          <td className="px-6 py-4 font-mono font-bold text-blue-600">{req.id}</td>
                          <td className="px-6 py-4 font-bold text-gray-800">{req.goods}</td>
                          <td className="px-6 py-4 text-center font-mono">{req.qty}</td>
                          <td className="px-6 py-4">
                             <div className="font-medium text-gray-700">{req.applicant}</div>
                             <div className="text-[10px] text-gray-400">{req.date}</div>
                          </td>
                          <td className="px-6 py-4 text-gray-500 italic max-w-xs truncate">"{req.reason}"</td>
                          <td className="px-6 py-4">
                             <span className={`px-2 py-1 rounded-full text-[10px] font-bold uppercase ${
                                req.status === '待审核' ? 'bg-yellow-100 text-yellow-700' :
                                req.status === '已审核' ? 'bg-green-100 text-green-700' :
                                req.status === '已转订单' ? 'bg-blue-100 text-blue-700' : 'bg-red-100 text-red-700'
                             }`}>
                                {req.status}
                             </span>
                          </td>
                          <td className="px-6 py-4 text-right">
                             <button className="text-blue-600 hover:underline font-bold text-xs uppercase">详情</button>
                             {req.status === '待审核' && <button className="ml-3 text-green-600 hover:underline font-bold text-xs uppercase">审核</button>}
                             {req.status === '已审核' && <button className="ml-3 text-indigo-600 hover:underline font-bold text-xs uppercase">转订单</button>}
                          </td>
                       </tr>
                    ))}
                 </tbody>
              </table>
           </div>
        </div>
      ) : (
        <div className="bg-white p-8 rounded-3xl shadow-xl border border-gray-100 max-w-3xl mx-auto animate-in slide-in-from-bottom-4 duration-300">
           <div className="flex items-center justify-between mb-8 border-b pb-4">
              <h2 className="text-xl font-black text-gray-800">提交新采购申请</h2>
              <button onClick={() => setView('list')} className="text-gray-400 hover:text-gray-600"><i className="fa-solid fa-xmark text-xl"></i></button>
           </div>
           <div className="grid grid-cols-1 md:grid-cols-2 gap-6 mb-8">
              <div className="md:col-span-2">
                 <label className="block text-sm font-bold text-gray-700 mb-2">选择商品 (支持搜索及扫码)</label>
                 <select className="w-full px-4 py-3 bg-gray-50 border border-gray-200 rounded-xl outline-none focus:ring-2 focus:ring-blue-500">
                    <option>请选择商品...</option>
                    <option>iPhone 15 Pro (SKU-1001)</option>
                    <option>MacBook M3 (SKU-2002)</option>
                 </select>
              </div>
              <div>
                 <label className="block text-sm font-bold text-gray-700 mb-2">申请数量</label>
                 <input type="number" placeholder="0" className="w-full px-4 py-3 bg-gray-50 border border-gray-200 rounded-xl outline-none focus:ring-2 focus:ring-blue-500" />
              </div>
              <div>
                 <label className="block text-sm font-bold text-gray-700 mb-2">期望到货日期</label>
                 <input type="date" className="w-full px-4 py-3 bg-gray-50 border border-gray-200 rounded-xl outline-none focus:ring-2 focus:ring-blue-500" />
              </div>
              <div className="md:col-span-2">
                 <label className="block text-sm font-bold text-gray-700 mb-2">申请原因/备注</label>
                 <textarea placeholder="请填写详细申请事由..." className="w-full px-4 py-3 bg-gray-50 border border-gray-200 rounded-xl outline-none focus:ring-2 focus:ring-blue-500 h-32 resize-none"></textarea>
              </div>
           </div>
           <div className="pt-6 border-t border-gray-100 flex justify-end space-x-3">
              <button onClick={() => setView('list')} className="px-6 py-3 bg-gray-100 text-gray-600 font-bold rounded-xl transition-all hover:bg-gray-200">取消</button>
              <button className="px-8 py-3 bg-blue-600 text-white font-black rounded-xl shadow-lg shadow-blue-500/30 hover:bg-blue-700 transition-all active:scale-95">提交申请</button>
           </div>
        </div>
      )}
    </div>
  );
};

export default PurchaseRequestView;
