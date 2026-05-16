
import React from 'react';
import { 
  AreaChart, Area, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer,
  PieChart, Pie, Cell, Legend, BarChart, Bar
} from 'recharts';

const profitData = [
  { name: '1月', 收入: 120000, 支出: 80000, 利润: 40000 },
  { name: '2月', 收入: 150000, 支出: 95000, 利润: 55000 },
  { name: '3月', 收入: 180000, 支出: 110000, 利润: 70000 },
  { name: '4月', 收入: 140000, 支出: 85000, 利润: 55000 },
  { name: '5月', 收入: 210000, 支出: 130000, 利润: 80000 },
  { name: '6月', 收入: 250000, 支出: 140000, 利润: 110000 },
];

const expenseBreakdown = [
  { name: '采购成本', value: 65, color: '#3b82f6' },
  { name: '人力资源', value: 15, color: '#8b5cf6' },
  { name: '营销费用', value: 10, color: '#ec4899' },
  { name: '行政/物流', value: 10, color: '#f59e0b' },
];

const FinanceReport: React.FC = () => {
  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">财务深度报表</h1>
          <p className="text-gray-500 text-sm">全方位洞察企业经营状况，助力精细化财务管理。</p>
        </div>
        <div className="flex space-x-2">
           <button className="bg-white border border-gray-200 text-gray-600 px-4 py-2 rounded-xl text-sm font-bold flex items-center hover:bg-gray-50">
             <i className="fa-solid fa-calendar mr-2"></i> 2024年度
           </button>
           <button className="bg-blue-600 text-white px-5 py-2 rounded-xl text-sm font-bold flex items-center shadow-lg hover:bg-blue-700">
             <i className="fa-solid fa-file-export mr-2"></i> 导出完整财报
           </button>
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-4 gap-6">
         <div className="bg-gradient-to-br from-blue-600 to-blue-700 p-6 rounded-3xl text-white shadow-xl shadow-blue-500/20">
            <p className="text-blue-100 text-xs font-bold uppercase mb-2">资产总计</p>
            <h3 className="text-2xl font-black">¥ 1,280,000</h3>
            <div className="mt-4 flex items-center text-xs text-blue-200">
               <i className="fa-solid fa-caret-up mr-1"></i> +8.5% 较年初
            </div>
         </div>
         <div className="bg-gradient-to-br from-indigo-600 to-indigo-700 p-6 rounded-3xl text-white shadow-xl shadow-indigo-500/20">
            <p className="text-indigo-100 text-xs font-bold uppercase mb-2">负债总计</p>
            <h3 className="text-2xl font-black">¥ 342,000</h3>
            <div className="mt-4 flex items-center text-xs text-indigo-200">
               <i className="fa-solid fa-caret-down mr-1"></i> -2.3% 较月初
            </div>
         </div>
         <div className="bg-gradient-to-br from-emerald-600 to-emerald-700 p-6 rounded-3xl text-white shadow-xl shadow-emerald-500/20">
            <p className="text-emerald-100 text-xs font-bold uppercase mb-2">本年净利润</p>
            <h3 className="text-2xl font-black">¥ 410,000</h3>
            <div className="mt-4 flex items-center text-xs text-emerald-200">
               <i className="fa-solid fa-caret-up mr-1"></i> 利润率 28.5%
            </div>
         </div>
         <div className="bg-gradient-to-br from-amber-500 to-amber-600 p-6 rounded-3xl text-white shadow-xl shadow-amber-500/20">
            <p className="text-amber-100 text-xs font-bold uppercase mb-2">经营现金流</p>
            <h3 className="text-2xl font-black">¥ 125,400</h3>
            <div className="mt-4 flex items-center text-xs text-amber-100">
               <i className="fa-solid fa-circle-info mr-1"></i> 现金充足
            </div>
         </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
         <div className="lg:col-span-2 bg-white p-6 rounded-3xl shadow-sm border border-gray-100">
            <div className="flex items-center justify-between mb-8">
               <h3 className="font-black text-gray-800">利润增长趋势 (Profitability)</h3>
               <div className="flex space-x-2">
                  <span className="flex items-center text-xs font-bold text-blue-600"><span className="w-3 h-1 bg-blue-600 mr-2"></span> 收入</span>
                  <span className="flex items-center text-xs font-bold text-gray-400"><span className="w-3 h-1 bg-gray-400 mr-2"></span> 支出</span>
               </div>
            </div>
            <div className="h-80">
               <ResponsiveContainer width="100%" height="100%">
                  <AreaChart data={profitData}>
                     <defs>
                        <linearGradient id="colorInc" x1="0" y1="0" x2="0" y2="1">
                           <stop offset="5%" stopColor="#3b82f6" stopOpacity={0.1}/>
                           <stop offset="95%" stopColor="#3b82f6" stopOpacity={0}/>
                        </linearGradient>
                     </defs>
                     <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#f1f5f9" />
                     <XAxis dataKey="name" axisLine={false} tickLine={false} tick={{fill: '#94a3b8', fontSize: 12}} dy={10} />
                     <YAxis axisLine={false} tickLine={false} tick={{fill: '#94a3b8', fontSize: 12}} />
                     <Tooltip 
                        contentStyle={{borderRadius: '16px', border: 'none', boxShadow: '0 20px 25px -5px rgba(0,0,0,0.1)'}}
                     />
                     <Area type="monotone" dataKey="收入" stroke="#3b82f6" strokeWidth={4} fillOpacity={1} fill="url(#colorInc)" />
                     <Area type="monotone" dataKey="支出" stroke="#94a3b8" strokeWidth={2} fillOpacity={0} />
                  </AreaChart>
               </ResponsiveContainer>
            </div>
         </div>

         <div className="bg-white p-6 rounded-3xl shadow-sm border border-gray-100">
            <h3 className="font-black text-gray-800 mb-8">成本费用构成 (Cost Breakdown)</h3>
            <div className="h-64 relative">
               <ResponsiveContainer width="100%" height="100%">
                  <PieChart>
                     <Pie
                        data={expenseBreakdown}
                        innerRadius={60}
                        outerRadius={80}
                        paddingAngle={5}
                        dataKey="value"
                     >
                        {expenseBreakdown.map((entry, index) => (
                           <Cell key={`cell-${index}`} fill={entry.color} />
                        ))}
                     </Pie>
                     <Tooltip />
                  </PieChart>
               </ResponsiveContainer>
               <div className="absolute inset-0 flex flex-col items-center justify-center pointer-events-none">
                  <span className="text-xs text-gray-400">总成本</span>
                  <span className="text-xl font-black text-gray-800">¥ 14.5万</span>
               </div>
            </div>
            <div className="mt-6 space-y-3">
               {expenseBreakdown.map(item => (
                  <div key={item.name} className="flex items-center justify-between">
                     <div className="flex items-center">
                        <span className="w-2 h-2 rounded-full mr-3" style={{backgroundColor: item.color}}></span>
                        <span className="text-sm text-gray-600">{item.name}</span>
                     </div>
                     <span className="text-sm font-bold text-gray-800">{item.value}%</span>
                  </div>
               ))}
            </div>
         </div>
      </div>

      <div className="bg-white rounded-3xl shadow-sm border border-gray-100 overflow-hidden">
         <div className="p-6 border-b border-gray-100 flex items-center justify-between">
            <h3 className="font-black text-gray-800">资金对账流水 (Bank Reconciliation)</h3>
            <button className="text-blue-600 text-sm font-bold">查看所有对账单 <i className="fa-solid fa-arrow-right ml-1"></i></button>
         </div>
         <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
               <thead className="bg-gray-50 text-gray-400 font-bold uppercase">
                  <tr>
                     <th className="px-6 py-4">流水单号</th>
                     <th className="px-6 py-4">收支类型</th>
                     <th className="px-6 py-4">往来对象</th>
                     <th className="px-6 py-4">对应银行</th>
                     <th className="px-6 py-4">金额</th>
                     <th className="px-6 py-4">确认状态</th>
                  </tr>
               </thead>
               <tbody className="divide-y divide-gray-100">
                  <tr className="hover:bg-gray-50 transition-colors">
                     <td className="px-6 py-4 font-mono font-bold">LS20240321001</td>
                     <td className="px-6 py-4"><span className="text-green-600 font-bold">销售回款</span></td>
                     <td className="px-6 py-4 font-medium text-gray-800">美团商户中心</td>
                     <td className="px-6 py-4 text-gray-500">招商银行 (8845)</td>
                     <td className="px-6 py-4 font-black">+ ¥ 55,000.00</td>
                     <td className="px-6 py-4"><span className="px-2 py-1 bg-green-100 text-green-700 rounded-full text-[10px] font-black uppercase">已勾对</span></td>
                  </tr>
                  <tr className="hover:bg-gray-50 transition-colors">
                     <td className="px-6 py-4 font-mono font-bold">LS20240320042</td>
                     <td className="px-6 py-4"><span className="text-red-600 font-bold">供应商付款</span></td>
                     <td className="px-6 py-4 font-medium text-gray-800">联想北京销售部</td>
                     <td className="px-6 py-4 text-gray-500">建设银行 (0012)</td>
                     <td className="px-6 py-4 font-black">- ¥ 32,000.00</td>
                     <td className="px-6 py-4"><span className="px-2 py-1 bg-yellow-100 text-yellow-700 rounded-full text-[10px] font-black uppercase">待确认</span></td>
                  </tr>
               </tbody>
            </table>
         </div>
      </div>
    </div>
  );
};

export default FinanceReport;
