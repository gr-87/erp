
import React, { useState } from 'react';

const StockTransfer: React.FC = () => {
  const transfers = [
    { id: 'DB2024031501', outWH: '一号中心仓', inWH: '二号极速仓', status: '待审核', creator: '张三', date: '2024-03-15' },
    { id: 'DB2024031002', outWH: '二号极速仓', inWH: '一号中心仓', status: '已完成', creator: '李四', date: '2024-03-10' },
  ];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">库存调拨</h1>
          <p className="text-gray-500 text-sm">灵活调配多仓库存，优化资源分布。</p>
        </div>
        <button className="bg-blue-600 hover:bg-blue-700 text-white px-5 py-2.5 rounded-xl font-bold flex items-center shadow-lg shadow-blue-500/30 transition-all active:scale-95">
          <i className="fa-solid fa-right-left mr-2"></i> 发起新调拨
        </button>
      </div>

      <div className="bg-white rounded-3xl shadow-sm border border-gray-100 overflow-hidden">
        <div className="p-6 border-b border-gray-100 bg-gray-50 flex items-center space-x-4">
           <div className="flex-1 max-w-sm relative">
              <input type="text" placeholder="搜索单号..." className="w-full pl-10 pr-4 py-2 border border-gray-200 rounded-xl text-sm" />
              <i className="fa-solid fa-magnifying-glass absolute left-3 top-1/2 -translate-y-1/2 text-gray-400"></i>
           </div>
           <select className="px-4 py-2 border border-gray-200 rounded-xl text-sm">
              <option>全部状态</option>
              <option>草稿</option>
              <option>待审核</option>
              <option>调出中</option>
              <option>已完成</option>
           </select>
        </div>
        
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="text-gray-400 font-bold uppercase border-b">
              <tr>
                <th className="px-6 py-4">单据编号</th>
                <th className="px-6 py-4">调出仓库</th>
                <th className="px-6 py-4 text-center"><i className="fa-solid fa-arrow-right-long"></i></th>
                <th className="px-6 py-4">调入仓库</th>
                <th className="px-6 py-4">状态</th>
                <th className="px-6 py-4">申请人</th>
                <th className="px-6 py-4 text-right">操作</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {transfers.map(t => (
                <tr key={t.id} className="hover:bg-gray-50 transition-colors">
                  <td className="px-6 py-4 font-mono font-bold text-gray-800">{t.id}</td>
                  <td className="px-6 py-4 font-medium text-blue-600">{t.outWH}</td>
                  <td className="px-6 py-4 text-center text-gray-300"><i className="fa-solid fa-right-long"></i></td>
                  <td className="px-6 py-4 font-medium text-indigo-600">{t.inWH}</td>
                  <td className="px-6 py-4">
                    <span className={`px-2 py-1 rounded-full text-[10px] font-bold ${
                      t.status === '已完成' ? 'bg-green-100 text-green-700' : 'bg-orange-100 text-orange-700 animate-pulse'
                    }`}>{t.status}</span>
                  </td>
                  <td className="px-6 py-4 text-gray-500">{t.creator}</td>
                  <td className="px-6 py-4 text-right">
                    <button className="text-blue-600 hover:underline font-bold text-xs uppercase">详情</button>
                    {t.status === '待审核' && (
                      <button className="ml-3 text-green-600 hover:underline font-bold text-xs uppercase">审核</button>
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

export default StockTransfer;
