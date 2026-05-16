
import React, { useState } from 'react';

interface CartItem {
  id: number;
  name: string;
  price: number;
  qty: number;
}

interface HoldOrder {
  id: number;
  time: string;
  items: CartItem[];
  total: number;
}

const POSView: React.FC = () => {
  const [cart, setCart] = useState<CartItem[]>([]);
  const [search, setSearch] = useState('');
  const [showCheckout, setShowCheckout] = useState(false);
  const [showReceipt, setShowReceipt] = useState(false);
  const [holdOrders, setHoldOrders] = useState<HoldOrder[]>([]);
  const [paymentMethod, setPaymentMethod] = useState('微信支付');
  const [discount, setDiscount] = useState(0);

  const goods = [
    { id: 1, name: 'iPhone 15', price: 5999, category: '手机' },
    { id: 2, name: 'MacBook Pro', price: 12999, category: '电脑' },
    { id: 3, name: 'AirPods Pro', price: 1899, category: '耳机' },
    { id: 4, name: 'iPad Air', price: 4799, category: '平板' },
    { id: 5, name: 'Apple Watch', price: 3199, category: '穿戴' },
    { id: 6, name: 'iMac', price: 9999, category: '电脑' },
  ];

  const addToCart = (g: any) => {
    setCart(prev => {
      const existing = prev.find(item => item.id === g.id);
      if (existing) {
        return prev.map(item => item.id === g.id ? { ...item, qty: item.qty + 1 } : item);
      }
      return [...prev, { id: g.id, name: g.name, price: g.price, qty: 1 }];
    });
  };

  const holdCurrentOrder = () => {
    if (cart.length === 0) return;
    const newHold: HoldOrder = {
      id: Date.now(),
      time: new Date().toLocaleTimeString(),
      items: [...cart],
      total: total
    };
    setHoldOrders([...holdOrders, newHold]);
    setCart([]);
  };

  const resumeHoldOrder = (order: HoldOrder) => {
    setCart(order.items);
    setHoldOrders(holdOrders.filter(o => o.id !== order.id));
  };

  const total = cart.reduce((sum, item) => sum + item.price * item.qty, 0);
  const finalTotal = total - discount;

  const handleCheckout = () => {
    setShowCheckout(false);
    setShowReceipt(true);
  };

  return (
    <div className="h-full flex flex-col lg:flex-row gap-6 animate-in fade-in duration-500">
      {/* Left: Goods Grid */}
      <div className="flex-1 flex flex-col min-w-0">
        <div className="bg-white p-4 rounded-2xl shadow-sm border border-gray-100 mb-6 flex items-center justify-between">
          <div className="relative flex-1 max-w-md">
            <span className="absolute inset-y-0 left-0 pl-3 flex items-center text-gray-400">
              <i className="fa-solid fa-barcode"></i>
            </span>
            <input 
              type="text" 
              placeholder="扫码或输入拼音搜索商品..." 
              className="w-full pl-10 pr-4 py-2 bg-gray-50 border border-gray-200 rounded-full focus:outline-none focus:ring-2 focus:ring-blue-500"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </div>
          <div className="flex space-x-2 ml-4">
             {['全部', '手机', '电脑', '耳机'].map(c => (
               <button key={c} className={`px-4 py-1.5 rounded-full text-xs font-bold transition-all ${c === '全部' ? 'bg-blue-600 text-white shadow-md' : 'bg-gray-100 text-gray-600 hover:bg-gray-200'}`}>
                 {c}
               </button>
             ))}
          </div>
        </div>

        <div className="grid grid-cols-2 md:grid-cols-3 xl:grid-cols-4 gap-4 overflow-y-auto pr-2 pb-6">
          {goods.map(g => (
            <button 
              key={g.id}
              onClick={() => addToCart(g)}
              className="bg-white p-4 rounded-2xl border border-gray-100 shadow-sm hover:shadow-xl hover:border-blue-200 transition-all flex flex-col text-left group"
            >
              <div className="w-full aspect-square bg-gray-50 rounded-xl mb-4 flex items-center justify-center text-gray-200 overflow-hidden relative">
                <i className="fa-solid fa-image text-4xl"></i>
                <div className="absolute inset-0 bg-blue-600/0 group-hover:bg-blue-600/10 transition-colors flex items-center justify-center">
                   <i className="fa-solid fa-plus text-white text-3xl opacity-0 group-hover:opacity-100 transition-opacity"></i>
                </div>
              </div>
              <p className="text-gray-400 text-[10px] font-bold uppercase mb-1">{g.category}</p>
              <h4 className="font-bold text-gray-800 mb-2 truncate">{g.name}</h4>
              <p className="text-blue-600 font-black">¥ {g.price.toLocaleString()}</p>
            </button>
          ))}
        </div>
      </div>

      {/* Right: Cart & Checkout */}
      <div className="w-full lg:w-96 flex flex-col bg-white rounded-3xl shadow-2xl border border-gray-100 overflow-hidden sticky top-6 self-start max-h-[calc(100vh-120px)]">
        <div className="p-6 bg-blue-600 text-white shrink-0">
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-xl font-bold">收银工作台</h3>
            <button onClick={() => setCart([])} className="text-blue-200 hover:text-white transition-colors">
              <i className="fa-solid fa-trash-can"></i>
            </button>
          </div>
          <div className="flex items-center space-x-3 bg-white/10 backdrop-blur-md p-3 rounded-xl border border-white/20">
             <img src="https://picsum.photos/40" className="w-10 h-10 rounded-full border border-white/30" />
             <div>
                <p className="text-xs font-bold">散客 (零售)</p>
                <p className="text-[10px] opacity-70">余额: ¥ 0.00</p>
             </div>
             <button className="ml-auto text-xs bg-white text-blue-600 px-3 py-1 rounded-full font-bold">选会员</button>
          </div>
        </div>

        <div className="flex-1 overflow-y-auto p-4 space-y-4">
          {cart.length === 0 ? (
            <div className="h-64 flex flex-col items-center justify-center text-gray-300">
               <i className="fa-solid fa-cart-shopping text-6xl mb-4 opacity-20"></i>
               <p className="text-sm font-medium">购物车是空的</p>
               {holdOrders.length > 0 && (
                 <div className="mt-6 w-full px-4">
                    <p className="text-xs font-bold text-gray-400 mb-2 border-b pb-1">挂单列表 ({holdOrders.length})</p>
                    {holdOrders.map(o => (
                      <button key={o.id} onClick={() => resumeHoldOrder(o)} className="w-full mb-2 p-2 bg-blue-50 text-blue-600 rounded-lg text-xs font-bold flex justify-between hover:bg-blue-100">
                         <span>时间: {o.time}</span>
                         <span>¥ {o.total.toLocaleString()}</span>
                      </button>
                    ))}
                 </div>
               )}
            </div>
          ) : (
            cart.map(item => (
              <div key={item.id} className="flex items-center justify-between p-3 rounded-xl hover:bg-gray-50 transition-colors">
                <div className="flex-1 min-w-0 pr-4">
                  <p className="text-sm font-bold text-gray-800 truncate">{item.name}</p>
                  <p className="text-xs text-gray-400">¥ {item.price.toLocaleString()} x {item.qty}</p>
                </div>
                <div className="flex items-center space-x-2">
                   <button 
                     onClick={() => setCart(cart.map(i => i.id === item.id ? { ...i, qty: Math.max(0, i.qty - 1) } : i).filter(i => i.qty > 0))}
                     className="w-6 h-6 rounded-full border border-gray-200 flex items-center justify-center hover:bg-gray-100 text-xs font-bold"
                   >-</button>
                   <span className="text-sm font-bold w-6 text-center">{item.qty}</span>
                   <button 
                     onClick={() => setCart(cart.map(i => i.id === item.id ? { ...i, qty: i.qty + 1 } : i))}
                     className="w-6 h-6 rounded-full border border-gray-200 flex items-center justify-center hover:bg-gray-100 text-xs font-bold"
                   >+</button>
                </div>
                <p className="text-sm font-bold text-gray-800 ml-4 w-20 text-right">¥ {(item.price * item.qty).toLocaleString()}</p>
              </div>
            ))
          )}
        </div>

        <div className="p-6 bg-gray-50 border-t border-gray-100 shrink-0">
          <div className="space-y-2 mb-6">
             <div className="flex justify-between text-sm text-gray-500">
               <span>合计数量</span>
               <span>{cart.reduce((a, b) => a + b.qty, 0)} 件</span>
             </div>
             <div className="flex justify-between text-sm text-gray-500">
               <span>订单折扣</span>
               <input 
                 type="number" 
                 value={discount} 
                 onChange={(e) => setDiscount(Number(e.target.value))}
                 className="w-20 bg-transparent text-right text-red-500 font-bold border-b border-gray-200 focus:outline-none" 
               />
             </div>
             <div className="flex justify-between text-xl font-black text-gray-800 pt-2 border-t border-dashed border-gray-300">
               <span>应收总计</span>
               <span className="text-blue-600">¥ {finalTotal.toLocaleString()}</span>
             </div>
          </div>

          <div className="grid grid-cols-2 gap-3 mb-3">
             <button onClick={holdCurrentOrder} className="py-3 bg-white border border-gray-200 rounded-xl text-gray-600 font-bold hover:bg-gray-100 active:scale-95 transition-all flex items-center justify-center">
               <i className="fa-solid fa-paperclip mr-2"></i> 挂单
             </button>
             <button className="py-3 bg-white border border-gray-200 rounded-xl text-gray-600 font-bold hover:bg-gray-100 active:scale-95 transition-all flex items-center justify-center">
               <i className="fa-solid fa-list-check mr-2"></i> 取单
             </button>
          </div>
          <button 
            disabled={cart.length === 0}
            onClick={() => setShowCheckout(true)}
            className="w-full py-5 bg-gradient-to-r from-blue-600 to-indigo-600 text-white rounded-2xl text-xl font-black shadow-xl shadow-blue-500/30 active:scale-95 transition-all disabled:opacity-50 disabled:scale-100"
          >
            去结算
          </button>
        </div>
      </div>

      {/* Checkout Modal */}
      {showCheckout && (
        <div className="fixed inset-0 z-[100] flex items-center justify-center p-4">
           <div className="absolute inset-0 bg-black/60 backdrop-blur-sm" onClick={() => setShowCheckout(false)}></div>
           <div className="bg-white rounded-3xl shadow-2xl w-full max-w-lg relative animate-in zoom-in-95 duration-200 overflow-hidden">
              <div className="p-6 bg-blue-600 text-white flex justify-between items-center">
                 <h3 className="text-xl font-bold">支付确认</h3>
                 <button onClick={() => setShowCheckout(false)}><i className="fa-solid fa-xmark text-xl"></i></button>
              </div>
              <div className="p-8 space-y-6">
                 <div className="text-center">
                    <p className="text-gray-400 font-bold uppercase text-xs mb-2">应付金额</p>
                    <h2 className="text-5xl font-black text-gray-800">¥ {finalTotal.toLocaleString()}</h2>
                 </div>
                 <div className="grid grid-cols-2 gap-3">
                    {['微信支付', '支付宝', '银行卡', '现金', '会员余额'].map(m => (
                      <button 
                        key={m} 
                        onClick={() => setPaymentMethod(m)}
                        className={`p-4 rounded-2xl border-2 font-bold transition-all flex flex-col items-center justify-center gap-2 ${
                          paymentMethod === m ? 'border-blue-600 bg-blue-50 text-blue-600 shadow-md scale-105' : 'border-gray-100 text-gray-400 hover:border-gray-200'
                        }`}
                      >
                         <i className={`fa-solid ${
                           m === '微信支付' ? 'fa-comment-dots text-green-500' : 
                           m === '支付宝' ? 'fa-bolt text-blue-500' : 
                           m === '银行卡' ? 'fa-credit-card' : 
                           m === '现金' ? 'fa-money-bill-1 text-emerald-500' : 'fa-wallet text-purple-500'
                         } text-2xl`}></i>
                         <span className="text-xs">{m}</span>
                      </button>
                    ))}
                 </div>
                 <div className="bg-gray-50 p-4 rounded-2xl border border-gray-100">
                    <div className="flex justify-between items-center text-sm">
                       <span className="text-gray-500">实收现金</span>
                       <input type="number" placeholder="¥ 0.00" className="bg-white border border-gray-200 rounded px-2 py-1 w-24 text-right font-bold" />
                    </div>
                    <div className="flex justify-between items-center mt-2 text-sm">
                       <span className="text-gray-500">找零</span>
                       <span className="font-bold text-emerald-600">¥ 0.00</span>
                    </div>
                 </div>
                 <button 
                   onClick={handleCheckout}
                   className="w-full py-4 bg-blue-600 text-white font-black rounded-2xl shadow-xl shadow-blue-500/30 hover:bg-blue-700 active:scale-95 transition-all"
                 >
                    完成支付并打印
                 </button>
              </div>
           </div>
        </div>
      )}

      {/* Receipt Preview */}
      {showReceipt && (
        <div className="fixed inset-0 z-[110] flex items-center justify-center p-4">
           <div className="absolute inset-0 bg-black/80 backdrop-blur-md"></div>
           <div className="bg-white w-full max-w-[320px] p-6 shadow-2xl relative animate-in slide-in-from-bottom-10 duration-500">
              <div className="text-center border-b border-dashed border-gray-300 pb-4 mb-4">
                 <div className="w-12 h-12 bg-blue-600 text-white rounded-lg flex items-center justify-center mx-auto mb-2">
                    <i className="fa-solid fa-rocket"></i>
                 </div>
                 <h4 className="font-black text-gray-800 uppercase tracking-widest">Smart ERP 零售小票</h4>
                 <p className="text-[10px] text-gray-400">流水号: RET-{Date.now().toString().slice(-8)}</p>
              </div>
              <div className="space-y-2 text-xs text-gray-600 mb-4">
                 {cart.map(item => (
                   <div key={item.id} className="flex justify-between">
                      <span className="flex-1 truncate mr-2">{item.name} x{item.qty}</span>
                      <span className="font-mono">¥{(item.price * item.qty).toLocaleString()}</span>
                   </div>
                 ))}
              </div>
              <div className="border-t border-dashed border-gray-300 pt-4 space-y-1 text-xs font-bold text-gray-800">
                 <div className="flex justify-between"><span>合计金额:</span><span>¥{total.toLocaleString()}</span></div>
                 <div className="flex justify-between text-red-500"><span>优惠折扣:</span><span>-¥{discount.toLocaleString()}</span></div>
                 <div className="flex justify-between text-lg font-black pt-2"><span>实付金额:</span><span>¥{finalTotal.toLocaleString()}</span></div>
                 <div className="flex justify-between text-[10px] text-gray-400 pt-2"><span>支付方式:</span><span>{paymentMethod}</span></div>
              </div>
              <div className="mt-8 text-center">
                 <i className="fa-solid fa-barcode text-4xl text-gray-300 block mb-2"></i>
                 <p className="text-[10px] text-gray-400 italic">谢谢惠顾，欢迎下次光临</p>
              </div>
              <div className="flex gap-2 mt-6">
                 <button onClick={() => { setShowReceipt(false); setCart([]); }} className="flex-1 py-3 bg-gray-100 text-gray-600 font-bold rounded-lg text-xs">关闭</button>
                 <button className="flex-1 py-3 bg-blue-600 text-white font-bold rounded-lg text-xs shadow-md"><i className="fa-solid fa-print mr-1"></i> 打印</button>
              </div>
           </div>
        </div>
      )}
    </div>
  );
};

export default POSView;
