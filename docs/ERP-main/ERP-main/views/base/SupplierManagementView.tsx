
import React from 'react';

const SupplierManagementView: React.FC = () => {
  const suppliers = [
    { id: 1, name: '苹果中国有限公司', contact: '张经理', phone: '13800138000', rating: 5, status: '正常', balance: 1254000 },
    { id: 2, name: '华为终端有限公司', contact: '李主管', phone: '13912345678', rating: 5, status: '正常', balance: 980000 },
    { id: 3, name: '联想北京销售部', contact: '王业务', phone: '13788889999', rating: 3, status: '冻结', balance: 450000 },
  ];

  return (
    <div className="space-y-6 animate-in fade-in duration-500">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">供应商管理</h1>
          <p className="text-gray-500 text-sm">管理上游供应链合作伙伴，记录资质与结算信息。</p>
        </div>
        <button className="bg-indigo-600 hover:bg-indigo-700 text-white px-5 py-2.5 rounded-xl font-bold flex items-center shadow-lg transition-all active:scale-95">
          <i className="fa-solid fa-truck mr-2"></i> 新增供应商
        </button>
      </div>

      <div className="bg-white p-6 rounded-2xl shadow-sm border border-gray-100">
        <div className="flex gap-4 mb-6">
           <input type="text" placeholder="搜索供应商名称/联系人..." className="flex-1 px-4 py-2 bg-gray-50 border border-gray-200 rounded-lg text-sm" />
           <select className="px-4 py-2 bg-gray-50 border border-gray-200 rounded-lg text-sm"><option>全部状态</option></select>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-gray-50 text-gray-400 font-bold uppercase border-b">
              <tr>
                <th className="px-6 py-4">供应商名称</th>
                <th className="px-6 py-4">联系信息</th>
                <th className="px-6 py-4">综合评分</th>
                <th className="px-6 py-4 text-right">应付余额</th>
                <th className="px-6 py-4 text-center">状态</th>
                <th className="px-6 py-4 text-right">操作</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {suppliers.map(s => (
                <tr key={s.id} className="hover:bg-indigo-50/20 transition-colors">
                  <td className="px-6 py-4 font-bold text-gray-800">{s.name}</td>
                  <td className="px-6 py-4">
                     <div className="text-gray-700">{s.contact}</div>
                     <div className="text-[10px] text-gray-400 font-mono">{s.phone}</div>
                  </td>
                  <td className="px-6 py-4 text-amber-400">
                     {[...Array(5)].map((_, i) => (
                       <i key={i} className={`fa-solid fa-star ${i < s.rating ? '' : 'opacity-20'}`}></i>
                     ))}
                  </td>
                  <td className="px-6 py-4 text-right font-black text-indigo-600">¥ {s.balance.toLocaleString()}</td>
                  <td className="px-6 py-4 text-center">
                    <span className={`px-2 py-1 rounded-full text-[10px] font-bold ${
                      s.status === '正常' ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'
                    }`}>{s.status}</span>
                  </td>
                  <td className="px-6 py-4 text-right">
                    <button className="text-indigo-600 hover:underline font-bold text-xs">资质</button>
                    <button className="ml-3 text-indigo-600 hover:underline font-bold text-xs uppercase">对账</button>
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

export default SupplierManagementView;
