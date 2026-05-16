
import React, { useState } from 'react';

const LogManagementView: React.FC = () => {
  const [activeTab, setActiveTab] = useState<'oper' | 'login'>('oper');

  const operLogs = [
    { id: 1, user: 'admin', module: '用户管理', type: '修改', result: '成功', ip: '127.0.0.1', time: '2024-03-22 14:20:11', desc: '修改张三的角色为销售' },
    { id: 2, user: 'zhangsan', module: '采购订单', type: '新增', result: '成功', ip: '192.168.1.10', time: '2024-03-22 13:55:04', desc: '创建单据PO20240322001' },
    { id: 3, user: 'lisi', module: '财务管理', type: '审批', result: '驳回', ip: '110.12.33.44', time: '2024-03-22 11:10:55', desc: '驳回采购申请PR2024031004' },
  ];

  const loginLogs = [
    { id: 1, user: 'admin', ip: '127.0.0.1', location: '本地', result: '成功', msg: '登录成功', time: '2024-03-22 09:00:22' },
    { id: 2, user: 'zhangsan', ip: '192.168.1.10', location: '局域网', result: '成功', msg: '登录成功', time: '2024-03-22 08:55:12' },
    { id: 3, user: 'guest', ip: '220.181.38.148', location: '上海', result: '失败', msg: '密码错误', time: '2024-03-22 08:30:45' },
  ];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">系统日志</h1>
          <p className="text-gray-500 text-sm">审计系统关键行为，监控异常登录及敏感操作。</p>
        </div>
        <div className="flex bg-white p-1 rounded-2xl shadow-sm border border-gray-100">
           <button 
             onClick={() => setActiveTab('oper')}
             className={`px-6 py-2 rounded-xl text-sm font-bold transition-all ${activeTab === 'oper' ? 'bg-blue-600 text-white shadow-md' : 'text-gray-400 hover:bg-gray-50'}`}
           >操作日志</button>
           <button 
             onClick={() => setActiveTab('login')}
             className={`px-6 py-2 rounded-xl text-sm font-bold transition-all ${activeTab === 'login' ? 'bg-blue-600 text-white shadow-md' : 'text-gray-400 hover:bg-gray-50'}`}
           >登录日志</button>
        </div>
      </div>

      <div className="bg-white rounded-3xl shadow-sm border border-gray-100 overflow-hidden flex flex-col min-h-[500px]">
        <div className="p-6 bg-gray-50/50 border-b border-gray-100 flex flex-wrap gap-4">
           <input type="text" placeholder="按操作人/模块搜索..." className="px-4 py-2 bg-white border border-gray-200 rounded-xl text-sm outline-none w-64" />
           <input type="date" className="px-4 py-2 bg-white border border-gray-200 rounded-xl text-sm outline-none" />
           <button className="px-6 py-2 bg-blue-600 text-white font-bold rounded-xl text-sm shadow-md shadow-blue-500/20">检索</button>
           <button className="ml-auto px-4 py-2 bg-white border border-gray-200 rounded-xl text-sm font-bold text-red-500 hover:bg-red-50">清理三个月前日志</button>
        </div>

        <div className="flex-1 overflow-x-auto">
          {activeTab === 'oper' ? (
            <table className="w-full text-left text-sm">
              <thead className="bg-white text-gray-400 font-bold uppercase border-b">
                <tr>
                  <th className="px-6 py-4">日志编号</th>
                  <th className="px-6 py-4">操作模块/类型</th>
                  <th className="px-6 py-4">操作人/IP</th>
                  <th className="px-6 py-4">操作描述</th>
                  <th className="px-6 py-4">状态</th>
                  <th className="px-6 py-4">时间</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100">
                {operLogs.map(log => (
                  <tr key={log.id} className="hover:bg-blue-50/20 transition-colors">
                    <td className="px-6 py-4 font-mono text-gray-400">{log.id}</td>
                    <td className="px-6 py-4">
                       <span className="font-bold text-gray-700">{log.module}</span>
                       <span className="ml-2 px-1.5 py-0.5 bg-blue-50 text-blue-600 rounded text-[10px] uppercase">{log.type}</span>
                    </td>
                    <td className="px-6 py-4">
                       <div className="font-medium text-gray-800">{log.user}</div>
                       <div className="text-[10px] text-gray-400 font-mono">{log.ip}</div>
                    </td>
                    <td className="px-6 py-4 text-gray-500 italic max-w-xs truncate">"{log.desc}"</td>
                    <td className="px-6 py-4">
                       <span className={`text-[10px] font-bold ${log.result === '成功' ? 'text-green-500' : 'text-red-500'}`}>
                          {log.result === '成功' ? <i className="fa-solid fa-circle-check mr-1"></i> : <i className="fa-solid fa-circle-xmark mr-1"></i>}
                          {log.result}
                       </span>
                    </td>
                    <td className="px-6 py-4 text-gray-400 text-xs">{log.time}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          ) : (
            <table className="w-full text-left text-sm">
              <thead className="bg-white text-gray-400 font-bold uppercase border-b">
                <tr>
                  <th className="px-6 py-4">账号</th>
                  <th className="px-6 py-4">登录IP/位置</th>
                  <th className="px-6 py-4">状态/信息</th>
                  <th className="px-6 py-4">登录时间</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100">
                {loginLogs.map(log => (
                  <tr key={log.id} className="hover:bg-blue-50/20 transition-colors">
                    <td className="px-6 py-4 font-bold text-gray-800">{log.user}</td>
                    <td className="px-6 py-4">
                       <div className="font-mono text-gray-700">{log.ip}</div>
                       <div className="text-[10px] text-gray-400 uppercase">{log.location}</div>
                    </td>
                    <td className="px-6 py-4">
                       <span className={`px-2 py-1 rounded-full text-[10px] font-bold ${log.result === '成功' ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'}`}>
                          {log.result} - {log.msg}
                       </span>
                    </td>
                    <td className="px-6 py-4 text-gray-500">{log.time}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </div>
    </div>
  );
};

export default LogManagementView;
