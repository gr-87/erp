
import React, { useState } from 'react';

interface GenericManagementProps {
  title: string;
  module: string;
}

const GenericManagement: React.FC<GenericManagementProps> = ({ title, module }) => {
  const [search, setSearch] = useState('');
  
  // Mock data generator
  const items = Array.from({ length: 8 }, (_, i) => ({
    id: i + 1,
    name: `${title} - 示例项 ${i + 1}`,
    code: `${module.toUpperCase()}_${100 + i}`,
    status: i % 3 === 0 ? '禁用' : '启用',
    date: '2024-03-20',
  }));

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">{title}</h1>
          <p className="text-gray-500 text-sm">管理系统中的{title}信息。</p>
        </div>
        <button className="bg-blue-600 hover:bg-blue-700 text-white px-5 py-2.5 rounded-xl font-bold flex items-center shadow-lg shadow-blue-500/30 transition-all active:scale-95">
          <i className="fa-solid fa-plus mr-2"></i> 新增{title.slice(-2)}
        </button>
      </div>

      <div className="bg-white p-6 rounded-2xl shadow-sm border border-gray-100">
        <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 mb-6">
          <div className="flex items-center space-x-2 flex-1">
            <div className="relative flex-1 max-w-sm">
              <span className="absolute inset-y-0 left-0 pl-3 flex items-center text-gray-400">
                <i className="fa-solid fa-magnifying-glass text-xs"></i>
              </span>
              <input 
                type="text" 
                placeholder="按名称或编码搜索..." 
                className="w-full pl-9 pr-4 py-2 bg-gray-50 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 transition-all"
                value={search}
                onChange={(e) => setSearch(e.target.value)}
              />
            </div>
            <button className="p-2 bg-gray-50 border border-gray-200 rounded-lg text-gray-600 hover:bg-gray-100">
              <i className="fa-solid fa-filter"></i>
            </button>
          </div>
          
          <div className="flex items-center space-x-2">
            <button className="px-4 py-2 bg-white border border-gray-200 rounded-lg text-sm text-gray-600 hover:bg-gray-50">
              批量删除
            </button>
            <button className="px-4 py-2 bg-white border border-gray-200 rounded-lg text-sm text-gray-600 hover:bg-gray-50">
              导出数据
            </button>
          </div>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left">
            <thead className="bg-gray-50 text-gray-500 text-xs font-bold uppercase tracking-wider">
              <tr>
                <th className="px-6 py-4 w-10">
                  <input type="checkbox" className="rounded" />
                </th>
                <th className="px-6 py-4">编号</th>
                <th className="px-6 py-4">名称</th>
                <th className="px-6 py-4">状态</th>
                <th className="px-6 py-4">更新时间</th>
                <th className="px-6 py-4 text-right">操作</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100 text-sm">
              {items.map((item) => (
                <tr key={item.id} className="hover:bg-blue-50/30 transition-colors group">
                  <td className="px-6 py-4">
                    <input type="checkbox" className="rounded" />
                  </td>
                  <td className="px-6 py-4 font-mono text-xs text-blue-600 font-bold">{item.code}</td>
                  <td className="px-6 py-4 font-medium text-gray-700">{item.name}</td>
                  <td className="px-6 py-4">
                    <span className={`px-3 py-1 rounded-full text-[10px] font-bold uppercase ${
                      item.status === '启用' ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'
                    }`}>
                      {item.status}
                    </span>
                  </td>
                  <td className="px-6 py-4 text-gray-500">{item.date}</td>
                  <td className="px-6 py-4 text-right space-x-3">
                    <button className="text-blue-600 hover:text-blue-800 font-bold text-xs uppercase">编辑</button>
                    <button className="text-red-600 hover:text-red-800 font-bold text-xs uppercase">删除</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        <div className="mt-6 flex items-center justify-between text-sm text-gray-500">
          <span>共 {items.length} 条数据</span>
          <div className="flex space-x-1">
            <button className="px-3 py-1 border border-gray-200 rounded bg-white hover:bg-gray-50 disabled:opacity-50">上一页</button>
            <button className="px-3 py-1 bg-blue-600 text-white rounded font-bold">1</button>
            <button className="px-3 py-1 border border-gray-200 rounded bg-white hover:bg-gray-50">2</button>
            <button className="px-3 py-1 border border-gray-200 rounded bg-white hover:bg-gray-50">3</button>
            <button className="px-3 py-1 border border-gray-200 rounded bg-white hover:bg-gray-50">下一页</button>
          </div>
        </div>
      </div>
    </div>
  );
};

export default GenericManagement;
