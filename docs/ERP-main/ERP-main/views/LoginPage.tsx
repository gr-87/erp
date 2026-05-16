
import React, { useState } from 'react';

interface LoginPageProps {
  onLogin: (token: string) => void;
}

const LoginPage: React.FC<LoginPageProps> = ({ onLogin }) => {
  const [username, setUsername] = useState('admin');
  const [password, setPassword] = useState('123456');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleLogin = (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    // Simulate API call
    setTimeout(() => {
      if (username === 'admin' && password === '123456') {
        onLogin('mock-jwt-token-' + Date.now());
      } else {
        setError('用户名或密码错误 (默认: admin/123456)');
      }
      setLoading(false);
    }, 1000);
  };

  return (
    <div className="min-h-screen flex flex-col md:flex-row bg-white">
      {/* Left side: branding/promo */}
      <div className="hidden md:flex md:w-1/2 bg-blue-600 items-center justify-center p-12 relative overflow-hidden">
        <div className="absolute top-0 left-0 w-full h-full opacity-10">
          <div className="absolute -top-10 -left-10 w-64 h-64 bg-white rounded-full"></div>
          <div className="absolute bottom-20 right-20 w-96 h-96 bg-white rounded-full"></div>
        </div>
        <div className="z-10 text-white max-w-lg text-center">
          <div className="w-20 h-20 bg-white/20 backdrop-blur-md rounded-2xl flex items-center justify-center mx-auto mb-8">
            <i className="fa-solid fa-rocket text-4xl"></i>
          </div>
          <h1 className="text-5xl font-extrabold mb-6 tracking-tight">智能轻量化 ERP</h1>
          <p className="text-xl text-blue-100 leading-relaxed font-light">
            集成 AI 助手的下一代企业管理方案，助力中小企业实现数字化转型。
          </p>
          <div className="mt-12 flex justify-center space-x-4">
             <div className="px-6 py-2 rounded-full bg-white/10 backdrop-blur-sm text-sm">零售</div>
             <div className="px-6 py-2 rounded-full bg-white/10 backdrop-blur-sm text-sm">采购</div>
             <div className="px-6 py-2 rounded-full bg-white/10 backdrop-blur-sm text-sm">财务</div>
             <div className="px-6 py-2 rounded-full bg-white/10 backdrop-blur-sm text-sm">AI 助手</div>
          </div>
        </div>
      </div>

      {/* Right side: Login form */}
      <div className="flex-1 flex flex-col justify-center items-center p-8 bg-gray-50">
        <div className="w-full max-w-md">
          <div className="md:hidden flex justify-center mb-8">
            <div className="flex items-center space-x-2 text-blue-600">
               <i className="fa-solid fa-rocket text-3xl"></i>
               <span className="text-2xl font-bold">Smart ERP</span>
            </div>
          </div>
          
          <div className="bg-white p-10 rounded-3xl shadow-2xl border border-gray-100">
            <div className="mb-10">
              <h2 className="text-3xl font-bold text-gray-900">登录系统</h2>
              <p className="text-gray-500 mt-2">请输入您的管理账号</p>
            </div>

            <form onSubmit={handleLogin} className="space-y-6">
              {error && (
                <div className="p-4 bg-red-50 border-l-4 border-red-500 text-red-700 text-sm rounded-md flex items-center">
                  <i className="fa-solid fa-circle-exclamation mr-3"></i>
                  {error}
                </div>
              )}

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">用户名 / 手机号 / 邮箱</label>
                <div className="relative">
                  <span className="absolute inset-y-0 left-0 pl-3 flex items-center text-gray-400">
                    <i className="fa-solid fa-user"></i>
                  </span>
                  <input
                    type="text"
                    required
                    value={username}
                    onChange={(e) => setUsername(e.target.value)}
                    className="block w-full pl-10 pr-3 py-3 border border-gray-200 rounded-xl bg-gray-50 text-gray-900 focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none transition-all"
                    placeholder="请输入用户名"
                  />
                </div>
              </div>

              <div>
                <div className="flex justify-between mb-2">
                  <label className="block text-sm font-medium text-gray-700">登录密码</label>
                  <a href="#" className="text-sm text-blue-600 hover:text-blue-800 transition-colors">忘记密码?</a>
                </div>
                <div className="relative">
                  <span className="absolute inset-y-0 left-0 pl-3 flex items-center text-gray-400">
                    <i className="fa-solid fa-lock"></i>
                  </span>
                  <input
                    type="password"
                    required
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    className="block w-full pl-10 pr-3 py-3 border border-gray-200 rounded-xl bg-gray-50 text-gray-900 focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none transition-all"
                    placeholder="请输入密码"
                  />
                </div>
              </div>

              <div className="flex items-center">
                <input id="remember" type="checkbox" className="h-4 w-4 text-blue-600 focus:ring-blue-500 border-gray-300 rounded" />
                <label htmlFor="remember" className="ml-2 block text-sm text-gray-700">7天免登录</label>
              </div>

              <button
                type="submit"
                disabled={loading}
                className="w-full flex justify-center items-center py-4 px-4 border border-transparent rounded-xl shadow-lg text-lg font-bold text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 transition-all active:scale-95 disabled:opacity-50"
              >
                {loading ? (
                  <>
                    <i className="fa-solid fa-spinner fa-spin mr-2"></i> 登录中...
                  </>
                ) : (
                  '立即登录'
                )}
              </button>
            </form>

            <div className="mt-8 pt-8 border-t border-gray-100">
              <div className="flex items-center justify-between text-sm text-gray-500">
                <span>还没有账号?</span>
                <a href="#" className="font-medium text-blue-600 hover:text-blue-800">立即联系销售人员</a>
              </div>
            </div>
          </div>
          
          <div className="mt-8 text-center text-gray-400 text-sm">
            <p>© 2024 智能轻量化 ERP 系统 | V2.0.0</p>
            <p className="mt-1">技术支持: support@example.com</p>
          </div>
        </div>
      </div>
    </div>
  );
};

export default LoginPage;
