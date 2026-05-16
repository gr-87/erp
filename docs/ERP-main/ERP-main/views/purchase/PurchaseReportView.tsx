
import React from 'react';
import { 
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer,
  LineChart, Line, Legend, AreaChart, Area
} from 'recharts';

const priceData = [
  { month: '1月', 供应商A: 7999, 供应商B: 8100, 供应商C: 8050 },
  { month: '2月', 供应商A: 7850, 供应商B: 7999, 供应商C: 8100 },
  { month: '3月', 供应商A: 7999, 供应商B: 7950, 供应商C: 7900 },
  { month: '4月', 供应商A: 7900, 供应商B: 7800, 供应商C: 7999 },
];

const PurchaseReportView: React.FC = () => {
  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">采购数据看板</h1>
          <p className="text-gray-500 text-sm">多维度分析采购支出、价格波动及供应商履约情况。</p>
        </div>
        <div className="flex gap-2">
           <button className="px-4 py-2 bg-white border border-gray-200 rounded-xl text-sm font-bold text-gray-600">
             <i className="fa-solid fa-calendar mr-2"></i> 2024Q1
           </button>
           <button className="px-4 py-2 bg-indigo-600 text-white rounded-xl text-sm font-bold shadow-lg shadow-indigo-500/20">
             <i className="fa-solid fa-file-export mr-2"></i> 导出经营分析
           </button>
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-4 gap-6">
         <div className="bg-white p-6 rounded-3xl shadow-sm border border-gray-100">
            <p className="text-gray-400 text-xs font-bold uppercase mb-1">采购总金额</p>
            <h3 className="text-3xl font-black text-gray-800">¥ 2,854,000</h3>
            <div className="mt-4 text-[10px] text-green-500 font-bold flex items-center">
               <i className="fa-solid fa-arrow-up mr-1"></i> +12.5% 较上月
            </div>
         </div>
         <div className="bg-white p-6 rounded-3xl shadow-sm border border-gray-100">
            <p className="text-gray-400 text-xs font-bold uppercase mb-1">活跃供应商</p>
            <h3 className="text-3xl font-black text-gray-800">24 <span className="text-sm font-normal text-gray-400">家</span></h3>
         </div>
         <div className="bg-white p-6 rounded-3xl shadow-sm border border-gray-100">
            <p className="text-gray-400 text-xs font-bold uppercase mb-1">订单执行率</p>
            <h3 className="text-3xl font-black text-indigo-600">92.4%</h3>
         </div>
         <div className="bg-white p-6 rounded-3xl shadow-sm border border-gray-100">
            <p className="text-gray-400 text-xs font-bold uppercase mb-1">平均入库周期</p>
            <h3 className="text-3xl font-black text-gray-800">3.2 <span className="text-sm font-normal text-gray-400">天</span></h3>
         </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
         {/* 采购价格波动图 */}
         <div className="bg-white p-8 rounded-3xl shadow-sm border border-gray-100">
            <div className="flex items-center justify-between mb-8">
               <h3 className="font-black text-gray-800">重点商品价格波动分析 (iPhone 15 Pro)</h3>
               <span className="text-xs text-blue-600 font-bold bg-blue-50 px-2 py-1 rounded">价格透明化监控</span>
            </div>
            <div className="h-80">
               <ResponsiveContainer width="100%" height="100%">
                  <LineChart data={priceData}>
                     <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#f1f5f9" />
                     <XAxis dataKey="month" axisLine={false} tickLine={false} tick={{fill: '#94a3b8', fontSize: 12}} />
                     <YAxis axisLine={false} tickLine={false} tick={{fill: '#94a3b8', fontSize: 12}} domain={['dataMin - 100', 'dataMax + 100']} />
                     <Tooltip contentStyle={{borderRadius: '16px', border: 'none', boxShadow: '0 10px 15px -3px rgba(0,0,0,0.1)'}} />
                     <Legend verticalAlign="top" align="right" height={36} iconType="circle" />
                     <Line type="monotone" dataKey="供应商A" stroke="#3b82f6" strokeWidth={3} dot={{r: 4}} activeDot={{r: 6}} />
                     <Line type="monotone" dataKey="供应商B" stroke="#10b981" strokeWidth={3} dot={{r: 4}} />
                     <Line type="monotone" dataKey="供应商C" stroke="#f59e0b" strokeWidth={3} dot={{r: 4}} />
                  </LineChart>
               </ResponsiveContainer>
            </div>
         </div>

         {/* 供应商应付对账摘要 */}
         <div className="bg-white rounded-3xl shadow-sm border border-gray-100 overflow-hidden flex flex-col">
            <div className="p-8 border-b border-gray-100 flex items-center justify-between">
               <h3 className="font-black text-gray-800">供应商往来对账摘要</h3>
               <button className="text-blue-600 text-xs font-bold hover:underline">详情账单 <i className="fa-solid fa-chevron-right ml-1"></i></button>
            </div>
            <div className="flex-1 p-8 space-y-6 overflow-y-auto max-h-80">
               {[
                 { name: '苹果中国有限公司', total: 1254000, paid: 800000, color: 'bg-blue-600' },
                 { name: '华为终端有限公司', total: 980000, paid: 980000, color: 'bg-green-500' },
                 { name: '联想北京销售部', total: 450000, paid: 120000, color: 'bg-red-500' },
                 { name: '小米通讯有限公司', total: 170000, paid: 150000, color: 'bg-orange-500' },
               ].map((item, idx) => (
                 <div key={idx}>
                    <div className="flex justify-between items-center mb-2">
                       <span className="text-sm font-bold text-gray-700">{item.name}</span>
                       <span className="text-xs font-mono text-gray-400">¥ {item.total.toLocaleString()}</span>
                    </div>
                    <div className="w-full h-2 bg-gray-100 rounded-full overflow-hidden">
                       <div className={`h-full ${item.color}`} style={{ width: `${(item.paid / item.total) * 100}%` }}></div>
                    </div>
                    <div className="flex justify-between mt-1">
                       <span className="text-[10px] text-gray-400">已付: ¥ {item.paid.toLocaleString()}</span>
                       <span className="text-[10px] font-bold text-gray-500">待付: ¥ {(item.total - item.paid).toLocaleString()}</span>
                    </div>
                 </div>
               ))}
            </div>
         </div>
      </div>
    </div>
  );
};

export default PurchaseReportView;
