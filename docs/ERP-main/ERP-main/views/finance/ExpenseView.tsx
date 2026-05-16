
import React from 'react';

const ExpenseView: React.FC = () => {
  const expenses = [
    { id: 1, type: '日常办公费', dept: '行政部', applicant: '张三', amount: 120, date: '2024-03-21', status: '待审批', desc: '购买办公文具' },
    { id: 2, type: '物流运费', dept: '仓储部', applicant: '李四', amount: 2500, date: '2024-03-20', status: '已通过', desc: '德邦快递月结费' },
    { id: 3, type: '差旅费', dept: '销售部', applicant: '王五', amount: 800, date: '2024-03-19', status: '已发放', desc: '出差上海客户回访' },
  ];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">费用管理</h1>
          <p className="text-gray-500 text-sm">管控非采购类经营支出，支持报销审批全流程。</p>
        </div>
        <button className="bg-purple-600 hover:bg-purple-700 text-white px-5 py-2.5 rounded-xl font-bold flex items-center shadow-lg transition-all active:scale-95">
          <i className="fa-solid fa-file-invoice mr-2"></i> 新增费用报销
        </button>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div className="bg-white p-6 rounded-2xl shadow-sm border border-gray-100 flex items-center">
           <div className="w-12 h-12 bg-purple-100 text-purple-600 rounded-full flex items-center justify-center text-xl mr-4">
              <i className="fa-solid fa-receipt"></i>
           </div>
           <div>
              <p className="text-gray-400 text-xs font-bold uppercase">本月待审费用</p>
              <h3 className="text-xl font-black text-gray-800">¥ 1,200</h3>
           </div>
        </div>
        <div className="bg-white p-6 rounded-2xl shadow-sm border border-gray-100 flex items-center">
           <div className="w-12 h-12 bg-green-100 text-green-600 rounded-full flex items-center justify-center text-xl mr-4">
              <i className="fa-solid fa-check-double"></i>
           </div>
           <div>
              <p className="text-gray-400 text-xs font-bold uppercase">本月已支出费用</p>
              <h3 className="text-xl font-black text-gray-800">¥ 8,540</h3>
           </div>
        </div>
        <div className="bg-white p-6 rounded-2xl shadow-sm border border-gray-100 flex items-center">
           <div className="w-12 h-12 bg-blue-100 text-blue-600 rounded-full flex items-center justify-center text-xl mr-4">
              <i className="fa-solid fa-chart-line"></i>
           </div>
           <div>
              <p className="text-gray-400 text-xs font-bold uppercase">费用控制率</p>
              <h3 className="text-xl font-black text-gray-800">92%</h3>
           </div>
        </div>
      </div>

      <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
        <div className="p-6 border-b border-gray-100 flex justify-between items-center">
           <h3 className="font-bold text-gray-800">报销明细</h3>
           <div className="flex space-x-2">
              <button className="text-xs bg-gray-100 px-3 py-1 rounded-full font-bold text-gray-500 hover:bg-purple-100 hover:text-purple-600 transition-colors">办公费</button>
              <button className="text-xs bg-gray-100 px-3 py-1 rounded-full font-bold text-gray-500 hover:bg-purple-100 hover:text-purple-600 transition-colors">运费</button>
              <button className="text-xs bg-gray-100 px-3 py-1 rounded-full font-bold text-gray-500 hover:bg-purple-100 hover:text-purple-600 transition-colors">差旅费</button>
           </div>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-gray-50 text-gray-400 font-bold uppercase">
              <tr>
                <th className="px-6 py-4">申请时间</th>
                <th className="px-6 py-4">申请部门/人</th>
                <th className="px-6 py-4">费用类型</th>
                <th className="px-6 py-4">备注描述</th>
                <th className="px-6 py-4">金额</th>
                <th className="px-6 py-4">当前状态</th>
                <th className="px-6 py-4 text-right">操作</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {expenses.map(row => (
                <tr key={row.id} className="hover:bg-gray-50 transition-colors">
                  <td className="px-6 py-4 text-gray-500">{row.date}</td>
                  <td className="px-6 py-4">
                    <div className="font-bold text-gray-800">{row.dept}</div>
                    <div className="text-xs text-gray-400">{row.applicant}</div>
                  </td>
                  <td className="px-6 py-4">
                    <span className="px-2 py-1 bg-purple-50 text-purple-600 rounded text-xs font-medium">{row.type}</span>
                  </td>
                  <td className="px-6 py-4 text-gray-600 italic">"{row.desc}"</td>
                  <td className="px-6 py-4 font-black text-gray-800">¥ {row.amount}</td>
                  <td className="px-6 py-4">
                    <div className="flex items-center">
                       {row.status === '待审批' ? (
                         <>
                           <i className="fa-solid fa-clock-rotate-left text-yellow-500 mr-2"></i>
                           <span className="text-yellow-700 font-bold text-xs">审核中</span>
                         </>
                       ) : row.status === '已通过' ? (
                        <>
                           <i className="fa-solid fa-circle-check text-green-500 mr-2"></i>
                           <span className="text-green-700 font-bold text-xs">待支付</span>
                         </>
                       ) : (
                        <>
                           <i className="fa-solid fa-circle-check text-blue-500 mr-2"></i>
                           <span className="text-blue-700 font-bold text-xs">已关闭</span>
                         </>
                       )}
                    </div>
                  </td>
                  <td className="px-6 py-4 text-right">
                    <button className="text-purple-600 hover:underline font-bold text-xs">查看详情</button>
                    {row.status === '待审批' && <button className="ml-3 text-red-600 hover:underline font-bold text-xs">驳回</button>}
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

export default ExpenseView;
