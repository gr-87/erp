
import React, { useState } from 'react';

const RoleManagementView: React.FC = () => {
  const [editingRole, setEditingRole] = useState<any>(null);

  const roles = [
    { id: 1, name: '超级管理员', code: 'admin', desc: '拥有全系统所有权限', count: 1 },
    { id: 2, name: '销售经理', code: 'sales_mgr', desc: '负责销售模块数据审批', count: 3 },
    { id: 3, name: '财务会计', code: 'finance_acc', desc: '应收应付核对、报销处理', count: 2 },
    { id: 4, name: '仓库员', code: 'wms_staff', desc: '入库确认、调拨处理', count: 5 },
  ];

  const permissions = [
    { id: 1, name: '系统管理', children: [{ id: 11, name: '用户管理' }, { id: 12, name: '角色管理' }] },
    { id: 2, name: '采购管理', children: [{ id: 21, name: '采购申请' }, { id: 22, name: '采购订单' }] },
    { id: 3, name: '库存管理', children: [{ id: 31, name: '库存查询' }, { id: 32, name: '库存调拨' }] },
  ];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">角色管理</h1>
          <p className="text-gray-500 text-sm">定义业务角色，分配具体的菜单及操作权限。</p>
        </div>
        <button className="bg-indigo-600 hover:bg-indigo-700 text-white px-5 py-2.5 rounded-xl font-bold flex items-center shadow-lg transition-all active:scale-95">
          <i className="fa-solid fa-user-shield mr-2"></i> 新增角色
        </button>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
         {roles.map(role => (
           <div key={role.id} className="bg-white p-6 rounded-3xl shadow-sm border border-gray-100 hover:shadow-xl transition-all group">
              <div className="flex items-center justify-between mb-4">
                 <div className="w-12 h-12 bg-indigo-50 rounded-2xl flex items-center justify-center text-indigo-600 group-hover:bg-indigo-600 group-hover:text-white transition-all">
                    <i className="fa-solid fa-shield-halved text-xl"></i>
                 </div>
                 <span className="px-2 py-1 bg-gray-100 text-gray-500 rounded text-[10px] font-bold">
                    用户数: {role.count}
                 </span>
              </div>
              <h3 className="text-lg font-black text-gray-800 mb-1">{role.name}</h3>
              <p className="text-xs text-indigo-500 font-mono mb-3 uppercase tracking-wider">{role.code}</p>
              <p className="text-xs text-gray-400 italic mb-6 leading-relaxed">"{role.desc}"</p>
              <div className="flex gap-2 pt-4 border-t border-gray-50">
                 <button onClick={() => setEditingRole(role)} className="flex-1 py-2 bg-gray-50 text-indigo-600 text-xs font-bold rounded-lg hover:bg-indigo-50 transition-colors">权限分配</button>
                 <button className="px-3 py-2 bg-gray-50 text-gray-400 text-xs rounded-lg hover:bg-red-50 hover:text-red-500 transition-colors"><i className="fa-solid fa-trash"></i></button>
              </div>
           </div>
         ))}
      </div>

      {/* Permission Drawer Simulator */}
      {editingRole && (
        <div className="fixed inset-0 z-[100] flex justify-end">
           <div className="absolute inset-0 bg-black/40 backdrop-blur-sm" onClick={() => setEditingRole(null)}></div>
           <div className="bg-white w-full max-w-md h-full relative shadow-2xl animate-in slide-in-from-right duration-300 flex flex-col">
              <div className="p-8 bg-indigo-600 text-white">
                 <h3 className="text-xl font-bold mb-1">权限分配: {editingRole.name}</h3>
                 <p className="text-xs opacity-70">勾选下方节点以授权，保存后即刻生效。</p>
              </div>
              <div className="flex-1 overflow-y-auto p-8 space-y-6">
                 {permissions.map(p => (
                   <div key={p.id}>
                      <div className="flex items-center gap-2 mb-3">
                         <input type="checkbox" defaultChecked className="rounded text-indigo-600" />
                         <span className="text-sm font-bold text-gray-800">{p.name}</span>
                      </div>
                      <div className="ml-6 space-y-2">
                         {p.children.map(c => (
                           <div key={c.id} className="flex items-center gap-2">
                              <input type="checkbox" defaultChecked className="rounded text-indigo-600" />
                              <span className="text-xs text-gray-500">{c.name}</span>
                              <div className="ml-auto flex gap-1">
                                 <span className="px-1.5 py-0.5 border border-gray-100 rounded text-[8px] font-bold text-gray-400">新增</span>
                                 <span className="px-1.5 py-0.5 border border-gray-100 rounded text-[8px] font-bold text-gray-400">修改</span>
                              </div>
                           </div>
                         ))}
                      </div>
                   </div>
                 ))}
              </div>
              <div className="p-8 border-t bg-gray-50 flex gap-3">
                 <button onClick={() => setEditingRole(null)} className="flex-1 py-4 bg-white border border-gray-200 rounded-2xl text-sm font-bold text-gray-500">取消</button>
                 <button className="flex-2 py-4 bg-indigo-600 text-white rounded-2xl text-sm font-black shadow-xl shadow-indigo-500/30">确认保存并同步</button>
              </div>
           </div>
        </div>
      )}
    </div>
  );
};

export default RoleManagementView;
