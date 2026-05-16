
import React, { useState } from 'react';

const StockQuery: React.FC = () => {
  const [view, setView] = useState<'all' | 'warning'>('all');

  const stockData = [
    { id: 1, name: 'iPhone 15 Pro', code: 'IPH15P', warehouse: '一号中心仓', category: '手机', stock: 15, safetyStock: 20, unitPrice: 7999 },
    { id: 2, name: 'MacBook M3', code: 'MACM3', warehouse: '二号极速仓', category: '电脑', stock: 50, safetyStock: 10, unitPrice: 12999 },
    { id: 3, name: 'AirPods 3', code: 'AIR3', warehouse: '一号中心仓', category: '耳机', stock: 5, safetyStock: 15, unitPrice: 1399 },
    { id: 4, name: 'iPad Pro', code: 'IPADP', warehouse: '一号中心仓', category: '平板', stock: 8, safetyStock: 10, unitPrice: 6599 },
  ];

  const filteredData = view === 'warning' ? stockData.filter(d => d.stock < d.safetyStock) : stockData;

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">库存查询与预警</h1>
          <p className="text-gray-500 text-sm">实时监控全仓位商品动态，保障库存安全。</p>
        </div>
        <div className="flex bg-white p-1 rounded-xl shadow-sm border border-gray-100">
           <button 
             onClick={() => setView('all')}
             className={`px-4 py-2 rounded-lg text-sm font-bold transition-all ${view === 'all' ? 'bg-blue-600 text-white' : 'text-gray-500 hover:bg-gray-50'}`}
           >全部库存</button>
           <button 
             onClick={() => setView('warning')}
             className={`px-4 py-2 rounded-lg text-sm font-bold transition-all flex items-center ${view === 'warning' ? 'bg-red-600 text-white' : 'text-gray-500 hover:bg-gray-50'}`}
           >
             库存预警
             <span className="ml-2 w-5 h-5 bg-white/20 rounded-full flex items-center justify-center text-[10px]">
               {stockData.filter(d => d.stock < d.safetyStock).length}
             </span>
           </button>
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div className="bg-white p-6 rounded-2xl shadow-sm border border-gray-100">
           <p className="text-gray-400 text-xs font-bold uppercase mb-2">库存总品种</p>
           <h3 className="text-3xl font-black text-gray-800">{stockData.length} <span className="text-sm font-normal text-gray-400">SKU</span></h3>
        </div>
        <div className="bg-white p-6 rounded-2xl shadow-sm border border-gray-100">
           <p className="text-gray-400 text-xs font-bold uppercase mb-2">总库存估值</p>
           <h3 className="text-3xl font-black text-blue-600">¥ {stockData.reduce((acc, curr) => acc + curr.stock * curr.unitPrice, 0).toLocaleString()}</h3>
        </div>
        <div className="bg-white p-6 rounded-2xl shadow-sm border border-gray-100 border-l-4 border-l-red-500">
           <p className="text-gray-400 text-xs font-bold uppercase mb-2">建议补货品种</p>
           <h3 className="text-3xl font-black text-red-600">{stockData.filter(d => d.stock < d.safetyStock).length}</h3>
        </div>
      </div>

      <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
        <div className="p-6 border-b border-gray-100 flex flex-col md:flex-row md:items-center justify-between gap-4">
          <div className="flex items-center space-x-2">
            <select className="bg-gray-50 border border-gray-200 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500">
              <option>全部仓库</option>
              <option>一号中心仓</option>
              <option>二号极速仓</option>
            </select>
            <select className="bg-gray-50 border border-gray-200 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500">
              <option>全部分类</option>
              <option>手机</option>
              <option>电脑</option>
            </select>
          </div>
          <div className="relative flex-1 max-w-xs">
            <input type="text" placeholder="搜索商品名称或条码..." className="w-full pl-10 pr-4 py-2 bg-gray-50 border border-gray-200 rounded-lg text-sm" />
            <i className="fa-solid fa-magnifying-glass absolute left-3 top-1/2 -translate-y-1/2 text-gray-400"></i>
          </div>
        </div>
        
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-gray-50 text-gray-500 font-bold uppercase">
              <tr>
                <th className="px-6 py-4">商品信息</th>
                <th className="px-6 py-4">所属仓库</th>
                <th className="px-6 py-4 text-center">当前库存</th>
                <th className="px-6 py-4 text-center">安全库存</th>
                <th className="px-6 py-4">库存状态</th>
                <th className="px-6 py-4 text-right">库存总额</th>
                <th className="px-6 py-4 text-right">操作</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {filteredData.map(item => (
                <tr key={item.id} className="hover:bg-gray-50 transition-colors">
                  <td className="px-6 py-4">
                    <div className="font-bold text-gray-800">{item.name}</div>
                    <div className="text-xs text-gray-400 font-mono">{item.code} | {item.category}</div>
                  </td>
                  <td className="px-6 py-4 text-gray-600">{item.warehouse}</td>
                  <td className={`px-6 py-4 text-center font-black ${item.stock < item.safetyStock ? 'text-red-600' : 'text-gray-800'}`}>
                    {item.stock}
                  </td>
                  <td className="px-6 py-4 text-center text-gray-500">{item.safetyStock}</td>
                  <td className="px-6 py-4">
                    {item.stock < item.safetyStock ? (
                      <span className="px-2 py-1 bg-red-100 text-red-700 text-[10px] font-bold rounded-full uppercase ring-1 ring-red-400">库存紧张</span>
                    ) : (
                      <span className="px-2 py-1 bg-green-100 text-green-700 text-[10px] font-bold rounded-full uppercase">充足</span>
                    )}
                  </td>
                  <td className="px-6 py-4 text-right font-mono text-gray-800">¥ {(item.stock * item.unitPrice).toLocaleString()}</td>
                  <td className="px-6 py-4 text-right">
                    <button className="text-blue-600 hover:underline font-bold text-xs uppercase">详情</button>
                    {item.stock < item.safetyStock && (
                      <button className="ml-3 text-red-600 hover:underline font-bold text-xs uppercase animate-pulse">一键补货</button>
                    )}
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

export default StockQuery;
