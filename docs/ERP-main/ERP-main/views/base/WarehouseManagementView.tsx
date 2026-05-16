
import React from 'react';

const WarehouseManagementView: React.FC = () => {
  const warehouses = [
    { id: 1, code: 'WH001', name: '一号中心仓', type: '主仓库', contact: '李四', phone: '13811112222', address: '上海市浦东新区...', status: '启用' },
    { id: 2, code: 'WH002', name: '二号极速仓', type: '分仓库', contact: '王五', phone: '13833334444', address: '北京市朝阳区...', status: '启用' },
    { id: 3, code: 'WH003', name: '退货质检仓', type: '退货仓', contact: '赵六', phone: '13855556666', address: '深圳市宝安区...', status: '启用' },
  ];

  return (
    <div className="space-y-6 animate-in fade-in duration-500">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">仓库管理</h1>
          <p className="text-gray-500 text-sm">配置仓库网点，支持多仓多点分布式库存管理。</p>
        </div>
        <button className="bg-gray-800 hover:bg-black text-white px-5 py-2.5 rounded-xl font-bold flex items-center shadow-lg transition-all active:scale-95">
          <i className="fa-solid fa-warehouse mr-2"></i> 新增仓库
        </button>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-6">
         {warehouses.map(w => (
           <div key={w.id} className="bg-white p-6 rounded-3xl shadow-sm border border-gray-100 hover:shadow-xl transition-all group">
              <div className="flex items-center justify-between mb-4">
                 <div className="w-12 h-12 bg-gray-50 rounded-2xl flex items-center justify-center text-gray-400 group-hover:bg-blue-600 group-hover:text-white transition-all">
                    <i className="fa-solid fa-warehouse text-xl"></i>
                 </div>
                 <span className={`px-3 py-1 rounded-full text-[10px] font-bold ${w.status === '启用' ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'}`}>
                    {w.status}
                 </span>
              </div>
              <h3 className="text-lg font-black text-gray-800 mb-1">{w.name}</h3>
              <p className="text-xs text-gray-400 font-mono mb-4">{w.code} | {w.type}</p>
              <div className="space-y-2 border-t pt-4">
                 <div className="flex items-center text-xs text-gray-500">
                    <i className="fa-solid fa-user w-5"></i> {w.contact}
                 </div>
                 <div className="flex items-center text-xs text-gray-500">
                    <i className="fa-solid fa-phone w-5"></i> {w.phone}
                 </div>
                 <div className="flex items-center text-xs text-gray-400 italic truncate">
                    <i className="fa-solid fa-location-dot w-5"></i> {w.address}
                 </div>
              </div>
              <div className="mt-6 flex gap-2">
                 <button className="flex-1 py-2 bg-gray-50 text-gray-600 text-xs font-bold rounded-lg hover:bg-gray-100">管理库存</button>
                 <button className="px-3 py-2 bg-gray-50 text-gray-600 text-xs font-bold rounded-lg hover:bg-gray-100"><i className="fa-solid fa-pen"></i></button>
              </div>
           </div>
         ))}
      </div>
    </div>
  );
};

export default WarehouseManagementView;
