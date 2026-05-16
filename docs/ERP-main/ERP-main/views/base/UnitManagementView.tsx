
import React from 'react';

const UnitManagementView: React.FC = () => {
  const units = [
    { id: 1, group: '数量组', name: '台', symbol: 'pcs', ratio: '1:1', isBase: true },
    { id: 2, group: '数量组', name: '箱', symbol: 'box', ratio: '1:12', isBase: false, desc: '1箱 = 12台' },
    { id: 3, group: '重量组', name: '千克', symbol: 'kg', ratio: '1:1', isBase: true },
    { id: 4, group: '重量组', name: '吨', symbol: 't', ratio: '1:1000', isBase: false, desc: '1吨 = 1000kg' },
  ];

  return (
    <div className="space-y-6 animate-in fade-in duration-500">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">计量单位</h1>
          <p className="text-gray-500 text-sm">定义业务中使用的多维单位系统及换算比例。</p>
        </div>
        <button className="bg-blue-600 hover:bg-blue-700 text-white px-5 py-2.5 rounded-xl font-bold flex items-center shadow-lg transition-all active:scale-95">
          <i className="fa-solid fa-ruler-combined mr-2"></i> 新增单位组
        </button>
      </div>

      <div className="bg-white rounded-3xl shadow-sm border border-gray-100 overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-gray-50 text-gray-400 font-bold uppercase border-b">
              <tr>
                <th className="px-6 py-4">单位组</th>
                <th className="px-6 py-4">单位名称</th>
                <th className="px-6 py-4">符号</th>
                <th className="px-6 py-4">换算比例</th>
                <th className="px-6 py-4">类型</th>
                <th className="px-6 py-4 text-right">操作</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {units.map(u => (
                <tr key={u.id} className="hover:bg-blue-50/20 transition-colors group">
                  <td className="px-6 py-4">
                    <span className="px-2 py-1 bg-gray-100 text-gray-600 rounded text-[10px] font-bold">{u.group}</span>
                  </td>
                  <td className="px-6 py-4 font-bold text-gray-800">{u.name}</td>
                  <td className="px-6 py-4 font-mono text-xs text-gray-400">{u.symbol}</td>
                  <td className="px-6 py-4">
                     <div className="font-mono text-blue-600 font-bold">{u.ratio}</div>
                     {u.desc && <div className="text-[10px] text-gray-400 italic">{u.desc}</div>}
                  </td>
                  <td className="px-6 py-4">
                    {u.isBase ? (
                      <span className="text-blue-600 text-xs font-bold uppercase">基准单位</span>
                    ) : (
                      <span className="text-gray-400 text-xs uppercase">辅单位</span>
                    )}
                  </td>
                  <td className="px-6 py-4 text-right">
                    <button className="text-blue-600 hover:underline font-bold text-xs">编辑</button>
                    {!u.isBase && <button className="ml-3 text-red-600 hover:underline font-bold text-xs">删除</button>}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
      <div className="bg-amber-50 p-6 rounded-3xl border border-amber-100">
         <h4 className="text-amber-800 font-bold mb-2 flex items-center">
            <i className="fa-solid fa-circle-info mr-2"></i> 关于单位换算
         </h4>
         <p className="text-xs text-amber-700 leading-relaxed">
            基准单位作为单位组内唯一的换算标准，换算比例统一为 1:1。所有辅单位必须通过基准单位进行定义。系统在采购及库存盘点时将自动基于此换算比例进行折算。
         </p>
      </div>
    </div>
  );
};

export default UnitManagementView;
