
import React, { useState } from 'react';

const SaleOrderView: React.FC = () => {
  const [view, setView] = useState<'list' | 'create'>('list');

  const orders = [
    { id: 'SO2024032201', customer: '腾讯科技有限公司', amount: 58000, date: '2024-03-22', status: '待审核', credit: '良好', salesman: 'admin' },
    { id: 'SO2024032015', customer: '北京字节跳动', amount: 220000, date: '2024-03-20', status: '部分发货', credit: '超额预警', salesman: '张三' },
    { id: 'SO2024031804', customer: '京东零售事业部', amount: 88000, date: '2024-03-18', status: '已完成', credit: '良好', salesman: 'admin' },
  ];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">销售订单</h1>
          <p className="text-gray-500 text-sm">管理正式销售契约，支持自动信用额度检查。</p>
        </div>
        {view === 'list' && (
          <button 
            onClick={() => setView('create')}
            className="bg-indigo-600 hover:bg-indigo-700 text-white px-5 py-2.5 rounded-xl font-bold flex items-center shadow-lg transition-all active:scale-95"
          >
            <i className="fa-solid fa-plus mr-2"></i> 新增销售订单
          </button>
        )}
      </div>

      {view === 'list' ? (
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
           <div className="p-6 bg-gray-50/50 border-b border-gray-100 flex flex-wrap gap-4">
              <div className="flex-1 min-w-[200px] relative">
                 <input type="text" placeholder="单号/客户/销售员" className="w-full pl-10 pr-4 py-2 border border-gray-200 rounded-lg text-sm" />
                 <i className="fa-solid fa-magnifying-glass absolute left-3 top-1/2 -translate-y-1/2 text-gray-400"></i>
              </div>
              <select className="px-4 py-2 border border-gray-200 rounded-lg text-sm bg-white">
                 <option>全部状态</option>
                 <option>待审核</option>
                 <option>部分发货</option>
                 <option>已发货</option>
                 <option>已完成</option>
              </select>
           </div>
           <div className="overflow-x-auto">
              <table className="w-full text-left text-sm">
                 <thead className="bg-white text-gray-400 font-bold uppercase border-b">
                    <tr>
                       <th className="px-6 py-4">订单编号</th>
                       <th className="px-6 py-4">客户/信用</th>
                       <th className="px-6 py-4">订单金额</th>
                       <th className="px-6 py-4">下单日期</th>
                       <th className="px-6 py-4">销售员</th>
                       <th className="px-6 py-4">状态</th>
                       <th className="px-6 py-4 text-right">操作</th>
                    </tr>
                 </thead>
                 <tbody className="divide-y divide-gray-100">
                    {orders.map(order => (
                       <tr key={order.id} className="hover:bg-indigo-50/20 transition-colors">
                          <td className="px-6 py-4 font-mono font-bold text-gray-800">{order.id}</td>
                          <td className="px-6 py-4">
                             <div className="font-medium text-gray-800">{order.customer}</div>
                             <div className={`text-[10px] font-bold ${order.credit === '良好' ? 'text-green-500' : 'text-red-500'}`}>
                                <i className="fa-solid fa-shield-halved mr-1"></i>信用: {order.credit}
                             </div>
                          </td>
                          <td className="px-6 py-4 font-black text-indigo-600">¥ {order.amount.toLocaleString()}</td>
                          <td className="px-6 py-4 text-gray-500">{order.date}</td>
                          <td className="px-6 py-4 text-gray-500">{order.salesman}</td>
                          <td className="px-6 py-4">
                             <span className={`px-2 py-1 rounded-full text-[10px] font-bold uppercase ${
                                order.status === '已完成' ? 'bg-green-100 text-green-700' :
                                order.status === '待审核' ? 'bg-yellow-100 text-yellow-700' : 'bg-indigo-100 text-indigo-700'
                             }`}>
                                {order.status}
                             </span>
                          </td>
                          <td className="px-6 py-4 text-right">
                             <button className="text-indigo-600 hover:underline font-bold text-xs">详情</button>
                             {order.status === '待审核' && <button className="ml-3 text-green-600 hover:underline font-bold text-xs">审核</button>}
                          </td>
                       </tr>
                    ))}
                 </tbody>
              </table>
           </div>
        </div>
      ) : (
        <div className="bg-white p-8 rounded-3xl shadow-xl border border-gray-100 max-w-4xl mx-auto animate-in slide-in-from-bottom-4 duration-300">
           <div className="flex items-center justify-between mb-8 border-b pb-4">
              <h2 className="text-xl font-black text-gray-800">创建新销售订单</h2>
              <button onClick={() => setView('list')} className="text-gray-400 hover:text-gray-600"><i className="fa-solid fa-xmark text-xl"></i></button>
           </div>
           <div className="grid grid-cols-1 md:grid-cols-2 gap-6 mb-8">
              <div>
                 <label className="block text-sm font-bold text-gray-700 mb-2">选择客户</label>
                 <select className="w-full px-4 py-3 bg-gray-50 border border-gray-200 rounded-xl outline-none focus:ring-2 focus:ring-indigo-500">
                    <option>腾讯科技有限公司</option>
                    <option>北京字节跳动</option>
                 </select>
                 <p className="mt-1 text-[10px] text-green-600 font-bold">可用信用额度: ¥ 500,000.00</p>
              </div>
              <div>
                 <label className="block text-sm font-bold text-gray-700 mb-2">预计发货日期</label>
                 <input type="date" className="w-full px-4 py-3 bg-gray-50 border border-gray-200 rounded-xl outline-none focus:ring-2 focus:ring-indigo-500" />
              </div>
              <div className="md:col-span-2">
                 <label className="block text-sm font-bold text-gray-700 mb-2">收货地址</label>
                 <input type="text" placeholder="详细地址..." className="w-full px-4 py-3 bg-gray-50 border border-gray-200 rounded-xl outline-none focus:ring-2 focus:ring-indigo-500" />
              </div>
           </div>
           <div className="mb-8">
              <div className="flex items-center justify-between mb-4">
                 <h4 className="font-bold text-gray-800">商品明细</h4>
                 <button className="text-xs text-indigo-600 font-bold"><i className="fa-solid fa-plus mr-1"></i>添加商品</button>
              </div>
              <table className="w-full text-sm border border-gray-100 rounded-xl overflow-hidden">
                 <thead className="bg-gray-50 text-gray-400 font-bold uppercase">
                    <tr>
                       <th className="px-4 py-3">商品</th>
                       <th className="px-4 py-3 text-center">数量</th>
                       <th className="px-4 py-3 text-right">单价</th>
                       <th className="px-4 py-3 text-right">小计</th>
                    </tr>
                 </thead>
                 <tbody>
                    <tr>
                       <td className="px-4 py-3 font-medium text-gray-700">iPhone 15 Pro Max</td>
                       <td className="px-4 py-3 text-center">10</td>
                       <td className="px-4 py-3 text-right font-mono">¥ 9,999.00</td>
                       <td className="px-4 py-3 text-right font-bold">¥ 99,990.00</td>
                    </tr>
                 </tbody>
              </table>
           </div>
           <div className="border-t pt-6 flex flex-col items-end space-y-2">
              <div className="text-sm text-gray-500">合计总额: <span className="text-xl font-black text-indigo-600 ml-2">¥ 99,990.00</span></div>
              <div className="flex space-x-3 mt-4">
                 <button onClick={() => setView('list')} className="px-6 py-3 bg-gray-100 text-gray-600 font-bold rounded-xl">取消</button>
                 <button className="px-8 py-3 bg-indigo-600 text-white font-bold rounded-xl shadow-lg shadow-indigo-500/30 hover:bg-indigo-700 transition-all">保存并提交审核</button>
              </div>
           </div>
        </div>
      )}
    </div>
  );
};

export default SaleOrderView;
