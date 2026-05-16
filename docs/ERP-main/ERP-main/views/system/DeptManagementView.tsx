
import React from 'react';

const DeptManagementView: React.FC = () => {
  const depts = [
    { id: 1, name: '智能ERP总部', code: 'HQ', leader: 'admin', sort: 1, status: '启用', time: '2024-01-01' },
    { id: 2, parentId: 1, name: '销售部', code: 'SALES', leader: '张三', sort: 1, status: '启用', time: '2024-01-05' },
    { id: 3, parentId: 1, name: '财务部', code: 'FINANCE', leader: '李四', sort: 2, status: '启用', time: '2024-01-05' },
    { id: 4, parentId: 1, name: '仓储物流部', code: 'WMS', leader: '王五', sort: 3, status: '启用', time: '2024-01-10' },
  ];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">部门管理</h1>
          <p className="text-gray-500 text-sm">构建组织架构树，管理企业内部各业务单元。</p>
        </div>
        <button className="bg-blue-600 hover:bg-blue-700 text-white px-5 py-2.5 rounded-xl font-bold flex items-center shadow-lg transition-all active:scale-95">
          <i className="fa-solid fa-folder-tree mr-2"></i> 新增部门
        </button>
      </div>

      <div className="bg-white rounded-3xl shadow-sm border border-gray-100 overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-gray-50 text-gray-400 font-bold uppercase border-b">
              <tr>
                <th className="px-6 py-4">部门名称</th>
                <th className="px-6 py-4">部门编码</th>
                <th className="px-6 py-4 text-center">排序</th>
                <th className="px-6 py-4">负责人</th>
                <th className="px-6 py-4">状态</th>
                <th className="px-6 py-4">创建日期</th>
                <th className="px-6 py-4 text-right">操作</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {depts.map(dept => (
                <tr key={dept.id} className="hover:bg-blue-50/20 transition-colors group">
                  <td className="px-6 py-4">
                     <div className="flex items-center">
                        {dept.parentId && <span className="mr-4 text-gray-300 ml-4">└─</span>}
                        <i className={`fa-solid ${dept.parentId ? 'fa-folder' : 'fa-building-columns'} mr-3 text-blue-500`}></i>
                        <span className={`font-bold ${dept.parentId ? 'text-gray-600' : 'text-gray-900 text-lg'}`}>{dept.name}</span>
                     </div>
                  </td>
                  <td className="px-6 py-4 font-mono text-xs text-gray-400 uppercase">{dept.code}</td>
                  <td className="px-6 py-4 text-center font-bold text-gray-600">{dept.sort}</td>
                  <td className="px-6 py-4 text-gray-700 font-medium">{dept.leader}</td>
                  <td className="px-6 py-4">
                    <span className="px-2 py-1 bg-green-100 text-green-700 rounded-full text-[10px] font-bold uppercase">{dept.status}</span>
                  </td>
                  <td className="px-6 py-4 text-gray-400 text-xs">{dept.time}</td>
                  <td className="px-6 py-4 text-right">
                    <button className="text-blue-600 hover:underline font-bold text-xs uppercase">编辑</button>
                    <button className="ml-3 text-red-600 hover:underline font-bold text-xs uppercase">停用</button>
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

export default DeptManagementView;
