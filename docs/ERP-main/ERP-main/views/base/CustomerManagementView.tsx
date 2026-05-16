
import React from 'react';

const CustomerManagementView: React.FC = () => {
  const customers = [
    { id: 1, name: '字节跳动采购部', type: '企业', contact: '张总', level: 'VIP', credit: 500000, salesman: 'admin' },
    { id: 2, name: '美团商户中心', type: '企业', contact: '李经理', level: '普通', credit: 200000, salesman: '张三' },
    { id: 3, name: '王小梅 (个人)', type: '个人', contact: '王小梅', level: 'VIP', credit: 5000, salesman: 'admin' },
  ];

  return (
    <div className="space-y-6 animate-in fade-in duration-500">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">客户管理</h1>
          <p className="text-gray-500 text-sm">管理销售渠道与最终用户，维护信用体系。</p>
        </div>
        <button className="bg-emerald-600 hover:bg-emerald-700 text-white px-5 py-2.5 rounded-xl font-bold flex items-center shadow-lg transition-all active:scale-95">
          <i className="fa-solid fa-users mr-2"></i> 新增客户
        </button>
      </div>

      <div className="bg-white p-6 rounded-2xl shadow-sm border border-gray-100">
        <div className="flex gap-4 mb-6">
           <input type="text" placeholder="搜索客户名称/联系方式..." className="flex-1 px-4 py-2 bg-gray-50 border border-gray-200 rounded-lg text-sm" />
           <select className="px-4 py-2 bg-gray-50 border border-gray-200 rounded-lg text-sm"><option>全部等级</option><option>VIP</option></select>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-gray-50 text-gray-400 font-bold uppercase border-b">
              <tr>
                <th className="px-6 py-4">客户名称/类型</th>
                <th className="px-6 py-4">联系人</th>
                <th className="px-6 py-4">客户等级</th>
                <th className="px-6 py-4 text-right">信用额度</th>
                <th className="px-6 py-4">所属销售员</th>
                <th className="px-6 py-4 text-right">操作</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {customers.map(c => (
                <tr key={c.id} className="hover:bg-emerald-50/20 transition-colors">
                  <td className="px-6 py-4">
                     <div className="font-bold text-gray-800">{c.name}</div>
                     <div className="text-[10px] text-gray-400">{c.type}客户</div>
                  </td>
                  <td className="px-6 py-4 text-gray-700">{c.contact}</td>
                  <td className="px-6 py-4">
                    <span className={`px-2 py-1 rounded-full text-[10px] font-bold ${
                      c.level === 'VIP' ? 'bg-amber-100 text-amber-700' : 'bg-gray-100 text-gray-600'
                    }`}>{c.level}</span>
                  </td>
                  <td className="px-6 py-4 text-right font-mono text-gray-800">¥ {c.credit.toLocaleString()}</td>
                  <td className="px-6 py-4 text-gray-500 font-medium">{c.salesman}</td>
                  <td className="px-6 py-4 text-right">
                    <button className="text-emerald-600 hover:underline font-bold text-xs uppercase">画像</button>
                    <button className="ml-3 text-emerald-600 hover:underline font-bold text-xs uppercase">财务</button>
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

export default CustomerManagementView;
