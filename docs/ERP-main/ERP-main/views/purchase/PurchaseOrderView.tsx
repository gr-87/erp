
import React, { useState } from 'react';

const PurchaseOrderView: React.FC = () => {
  const [view, setView] = useState<'list' | 'create'>('list');

  const orders = [
    { id: 'PO20240322001', supplier: '苹果中国有限公司', total: 399950, date: '2024-03-22', status: '待审核', delivery: '2024-04-01' },
    { id: 'PO20240315012', supplier: '华为终端有限公司', total: 125000, date: '2024-03-15', status: '部分入库', delivery: '2024-03-20' },
    { id: 'PO20240310005', supplier: '联想北京销售部', total: 64000, date: '2024-03-10', status: '已完成', delivery: '2024-03-12' },
  ];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">采购订单</h1>
          <p className="text-gray-500 text-sm">正式采购合同管理，支持全生命周期状态追踪。</p>
        </div>
        {view === 'list' && (
          <button 
            onClick={() => setView('create')}
            className="bg-indigo-600 hover:bg-indigo-700 text-white px-5 py-2.5 rounded-xl font-bold flex items-center shadow-lg transition-all active:scale-95"
          >
            <i className="fa-solid fa-file-contract mr-2"></i> 创建采购订单
          </button>
        )}
      </div>

      {view === 'list' ? (
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
           <div className="p-6 bg-gray-50/50 border-b border-gray-100 flex flex-wrap gap-4">
              <input type="text" placeholder="订单号/供应商" className="px-4 py-2 border border-gray-200 rounded-lg text-sm bg-white flex-1 max-w-xs" />
              <input type="date" className="px-4 py-2 border border-gray-200 rounded-lg text-sm bg-white" />
              <select className="px-4 py-2 border border-gray-200 rounded-lg text-sm bg-white">
                 <option>全部状态</option>
                 <option>草稿</option>
                 <option>待审核</option>
                 <option>部分入库</option>
                 <option>已完成</option>
                 <option>已关闭</option>
              </select>
           </div>
           <div className="overflow-x-auto">
              <table className="w-full text-left text-sm">
                 <thead className="bg-white text-gray-400 font-bold uppercase border-b">
                    <tr>
                       <th className="px-6 py-4">订单编号</th>
                       <th className="px-6 py-4">供应商信息</th>
                       <th className="px-6 py-4">订单总额</th>
                       <th className="px-6 py-4">下单日期</th>
                       <th className="px-6 py-4">预计到货</th>
                       <th className="px-6 py-4">状态</th>
                       <th className="px-6 py-4 text-right">操作</th>
                    </tr>
                 </thead>
                 <tbody className="divide-y divide-gray-100">
                    {orders.map(order => (
                       <tr key={order.id} className="hover:bg-indigo-50/20 transition-colors">
                          <td className="px-6 py-4 font-mono font-bold text-indigo-700">{order.id}</td>
                          <td className="px-6 py-4 font-bold text-gray-800">{order.supplier}</td>
                          <td className="px-6 py-4 font-black">¥ {order.total.toLocaleString()}</td>
                          <td className="px-6 py-4 text-gray-500">{order.date}</td>
                          <td className="px-6 py-4 text-gray-500">{order.delivery}</td>
                          <td className="px-6 py-4">
                             <span className={`px-2 py-1 rounded-full text-[10px] font-bold uppercase ${
                                order.status === '已完成' ? 'bg-green-100 text-green-700' :
                                order.status === '部分入库' ? 'bg-indigo-100 text-indigo-700' :
                                order.status === '待审核' ? 'bg-yellow-100 text-yellow-700' : 'bg-gray-100 text-gray-700'
                             }`}>
                                {order.status}
                             </span>
                          </td>
                          <td className="px-6 py-4 text-right">
                             <button className="text-indigo-600 hover:underline font-bold text-xs">详情</button>
                             {order.status === '待审核' && <button className="ml-3 text-green-600 hover:underline font-bold text-xs uppercase">审核</button>}
                             {order.status === '已完成' && <button className="ml-3 text-red-600 hover:underline font-bold text-xs uppercase">入库详情</button>}
                          </td>
                       </tr>
                    ))}
                 </tbody>
              </table>
           </div>
        </div>
      ) : (
        <div className="bg-white p-8 rounded-3xl shadow-xl border border-gray-100 max-w-5xl mx-auto animate-in slide-in-from-bottom-4 duration-300">
           <div className="flex items-center justify-between mb-8 border-b pb-4">
              <h2 className="text-xl font-black text-gray-800">创建采购订单</h2>
              <button onClick={() => setView('list')} className="text-gray-400 hover:text-gray-600"><i className="fa-solid fa-xmark text-xl"></i></button>
           </div>
           <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
              <div>
                 <label className="block text-sm font-bold text-gray-700 mb-2">选择供应商</label>
                 <select className="w-full px-4 py-3 bg-gray-50 border border-gray-200 rounded-xl outline-none focus:ring-2 focus:ring-indigo-500">
                    <option>苹果中国有限公司</option>
                    <option>华为终端有限公司</option>
                 </select>
              </div>
              <div>
                 <label className="block text-sm font-bold text-gray-700 mb-2">收货仓库</label>
                 <select className="w-full px-4 py-3 bg-gray-50 border border-gray-200 rounded-xl outline-none focus:ring-2 focus:ring-indigo-500">
                    <option>一号中心仓</option>
                    <option>二号极速仓</option>
                 </select>
              </div>
              <div>
                 <label className="block text-sm font-bold text-gray-700 mb-2">预计到货日期</label>
                 <input type="date" className="w-full px-4 py-3 bg-gray-50 border border-gray-200 rounded-xl outline-none focus:ring-2 focus:ring-indigo-500" />
              </div>
           </div>
           <div className="mb-8">
              <div className="flex items-center justify-between mb-4">
                 <h4 className="font-bold text-gray-800">采购商品明细</h4>
                 <button className="text-xs text-indigo-600 font-bold hover:underline"><i className="fa-solid fa-plus mr-1"></i>添加商品行</button>
              </div>
              <table className="w-full text-sm border border-gray-100 rounded-xl overflow-hidden">
                 <thead className="bg-gray-50 text-gray-400 font-bold uppercase">
                    <tr>
                       <th className="px-4 py-3">商品</th>
                       <th className="px-4 py-3 text-center">采购数量</th>
                       <th className="px-4 py-3 text-right">采购单价</th>
                       <th className="px-4 py-3 text-right">合计</th>
                    </tr>
                 </thead>
                 <tbody>
                    <tr>
                       <td className="px-4 py-3 font-medium text-gray-700">iPhone 15 Pro Max</td>
                       <td className="px-4 py-3 text-center">50</td>
                       <td className="px-4 py-3 text-right font-mono text-gray-400 italic">¥ 7,999.00</td>
                       <td className="px-4 py-3 text-right font-bold">¥ 399,950.00</td>
                    </tr>
                 </tbody>
              </table>
           </div>
           <div className="border-t pt-6 flex flex-col items-end space-y-2">
              <div className="text-sm text-gray-500">订单总金额: <span className="text-2xl font-black text-indigo-600 ml-2">¥ 399,950.00</span></div>
              <div className="flex space-x-3 mt-6">
                 <button onClick={() => setView('list')} className="px-6 py-3 bg-gray-100 text-gray-600 font-bold rounded-xl hover:bg-gray-200 transition-all">取消</button>
                 <button className="px-8 py-3 bg-indigo-600 text-white font-black rounded-xl shadow-lg shadow-indigo-500/30 hover:bg-indigo-700 transition-all active:scale-95">保存并提交审核</button>
              </div>
           </div>
        </div>
      )}
    </div>
  );
};

export default PurchaseOrderView;
