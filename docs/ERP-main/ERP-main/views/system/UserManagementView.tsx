
import React, { useState } from 'react';

const UserManagementView: React.FC = () => {
  const [showModal, setShowModal] = useState(false);
  
  const users = [
    { id: 1, username: 'admin', nickname: '超级管理员', dept: '总部', role: 'admin', phone: '13800000000', status: '正常', time: '2024-03-22' },
    { id: 2, username: 'zhangsan', nickname: '张三', dept: '销售部', role: 'sales', phone: '13911112222', status: '正常', time: '2024-03-20' },
    { id: 3, username: 'lisi', nickname: '李四', dept: '财务部', role: 'finance', phone: '13733334444', status: '正常', time: '2024-03-18' },
    { id: 4, username: 'wangwu', nickname: '王五', dept: '仓储部', role: 'wms', phone: '13655556666', status: '禁用', time: '2024-03-15' },
  ];

  return (
    <div className="space-y-6 animate-in fade-in duration-500">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">用户管理</h1>
          <p className="text-gray-500 text-sm">维护系统操作人员账号，支持角色分配与部门关联。</p>
        </div>
        <button 
          onClick={() => setShowModal(true)}
          className="bg-blue-600 hover:bg-blue-700 text-white px-5 py-2.5 rounded-xl font-bold flex items-center shadow-lg transition-all active:scale-95"
        >
          <i className="fa-solid fa-user-plus mr-2"></i> 新增用户
        </button>
      </div>

      <div className="bg-white p-6 rounded-2xl shadow-sm border border-gray-100">
        <div className="flex flex-wrap gap-4 mb-6">
           <input type="text" placeholder="按用户名/手机号搜索..." className="flex-1 min-w-[200px] px-4 py-2 bg-gray-50 border border-gray-200 rounded-xl text-sm outline-none focus:ring-2 focus:ring-blue-500" />
           <select className="px-4 py-2 bg-gray-50 border border-gray-200 rounded-xl text-sm outline-none">
              <option>所属部门</option>
              <option>总部</option>
              <option>销售部</option>
              <option>财务部</option>
           </select>
           <select className="px-4 py-2 bg-gray-50 border border-gray-200 rounded-xl text-sm outline-none">
              <option>状态</option>
              <option>正常</option>
              <option>禁用</option>
           </select>
           <button className="px-6 py-2 bg-gray-100 hover:bg-gray-200 text-gray-600 font-bold rounded-xl text-sm transition-colors">查询</button>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-gray-50 text-gray-400 font-bold uppercase border-b">
              <tr>
                <th className="px-6 py-4">账号信息</th>
                <th className="px-6 py-4">所属部门</th>
                <th className="px-6 py-4">角色</th>
                <th className="px-6 py-4 text-center">状态</th>
                <th className="px-6 py-4">创建时间</th>
                <th className="px-6 py-4 text-right">操作</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {users.map(u => (
                <tr key={u.id} className="hover:bg-blue-50/20 transition-colors group">
                  <td className="px-6 py-4">
                     <div className="flex items-center space-x-3">
                        <img src={`https://i.pravatar.cc/150?u=${u.username}`} className="w-8 h-8 rounded-full border border-gray-100" />
                        <div>
                           <div className="font-bold text-gray-800">{u.nickname}</div>
                           <div className="text-[10px] text-gray-400 font-mono">{u.username} | {u.phone}</div>
                        </div>
                     </div>
                  </td>
                  <td className="px-6 py-4 text-gray-600">{u.dept}</td>
                  <td className="px-6 py-4">
                    <span className="px-2 py-0.5 bg-indigo-50 text-indigo-600 rounded text-[10px] font-bold uppercase">{u.role}</span>
                  </td>
                  <td className="px-6 py-4 text-center">
                    <span className={`px-2 py-1 rounded-full text-[10px] font-bold ${
                      u.status === '正常' ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'
                    }`}>{u.status}</span>
                  </td>
                  <td className="px-6 py-4 text-gray-500">{u.time}</td>
                  <td className="px-6 py-4 text-right">
                    <button className="text-blue-600 hover:underline font-bold text-xs uppercase">编辑</button>
                    <button className="ml-3 text-red-600 hover:underline font-bold text-xs uppercase">删除</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* User Edit Modal */}
      {showModal && (
        <div className="fixed inset-0 z-[100] flex items-center justify-center p-4">
           <div className="absolute inset-0 bg-black/60 backdrop-blur-sm" onClick={() => setShowModal(false)}></div>
           <div className="bg-white rounded-3xl shadow-2xl w-full max-w-lg relative animate-in zoom-in-95 overflow-hidden">
              <div className="p-6 bg-blue-600 text-white flex justify-between items-center">
                 <h3 className="text-xl font-bold">新增/编辑用户</h3>
                 <button onClick={() => setShowModal(false)}><i className="fa-solid fa-xmark text-xl"></i></button>
              </div>
              <div className="p-8 space-y-4">
                 <div className="grid grid-cols-2 gap-4">
                    <div>
                       <label className="block text-[10px] font-black text-gray-400 uppercase mb-1">用户名</label>
                       <input type="text" className="w-full p-3 bg-gray-50 border border-gray-200 rounded-xl text-sm" placeholder="例如: admin" />
                    </div>
                    <div>
                       <label className="block text-[10px] font-black text-gray-400 uppercase mb-1">用户昵称</label>
                       <input type="text" className="w-full p-3 bg-gray-50 border border-gray-200 rounded-xl text-sm" placeholder="例如: 超级管理员" />
                    </div>
                    <div>
                       <label className="block text-[10px] font-black text-gray-400 uppercase mb-1">所属部门</label>
                       <select className="w-full p-3 bg-gray-50 border border-gray-200 rounded-xl text-sm">
                          <option>总部</option>
                          <option>销售部</option>
                       </select>
                    </div>
                    <div>
                       <label className="block text-[10px] font-black text-gray-400 uppercase mb-1">分配角色</label>
                       <select className="w-full p-3 bg-gray-50 border border-gray-200 rounded-xl text-sm">
                          <option>超级管理员</option>
                          <option>销售专员</option>
                       </select>
                    </div>
                    <div className="col-span-2">
                       <label className="block text-[10px] font-black text-gray-400 uppercase mb-1">设置初始密码</label>
                       <div className="relative">
                          <input type="password" defaultValue="123456" className="w-full p-3 bg-gray-50 border border-gray-200 rounded-xl text-sm" />
                          <span className="absolute right-3 top-1/2 -translate-y-1/2 text-[10px] text-green-500 font-bold uppercase">强度: 强</span>
                       </div>
                    </div>
                 </div>
                 <div className="pt-6">
                    <button className="w-full py-4 bg-blue-600 text-white font-black rounded-2xl shadow-xl shadow-blue-500/20 active:scale-95 transition-all">保存用户信息</button>
                 </div>
              </div>
           </div>
        </div>
      )}
    </div>
  );
};

export default UserManagementView;
