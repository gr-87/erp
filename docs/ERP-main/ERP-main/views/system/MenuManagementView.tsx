
import React, { useState, useEffect } from 'react';
import axios from 'axios';

interface Menu {
  id: number;
  parentId?: number;
  name: string;
  type: number;
  code?: string;
  icon?: string;
  sort: number;
  status: number;
  children?: Menu[];
}

const MenuManagementView: React.FC = () => {
  const [menus, setMenus] = useState<Menu[]>([]);
  const [loading, setLoading] = useState(true);
  const [expandedIds, setExpandedIds] = useState<Set<number>>(new Set());

  // 获取菜单数据
  useEffect(() => {
    const fetchMenus = async () => {
      try {
        const response = await axios.get('/api/v1/system/permissions/tree');
        if (response.data.code === 200) {
          const data = response.data.data || [];
          console.log('获取到的菜单数据:', data);
          console.log('初始expandedIds:', expandedIds);
          setMenus(data);
        }
      } catch (error) {
        console.error('获取菜单数据失败:', error);
      } finally {
        setLoading(false);
      }
    };
    fetchMenus();
  }, []);

  // 将树形数据扁平化为列表，只展示展开的节点
  const flattenTree = (nodes: Menu[], level: number = 0): any[] => {
    const result: any[] = [];
    nodes.forEach(node => {
      result.push({ ...node, level });
      // 只有当节点被展开时，才递归处理其子节点
      if (expandedIds.has(node.id) && node.children && node.children.length > 0) {
        result.push(...flattenTree(node.children, level + 1));
      }
    });
    return result;
  };

  const treeMenus = flattenTree(menus);
  console.log('扁平化后的菜单:', treeMenus);
  console.log('当前expandedIds:', Array.from(expandedIds));

  // 检查菜单是否有子项
  const hasChildren = (menu: any) => {
    return menu.children && menu.children.length > 0;
  };

  // 切换展开/折叠状态
  const toggleExpand = (menuId: number) => {
    setExpandedIds(prev => {
      const newSet = new Set(prev);
      if (newSet.has(menuId)) {
        newSet.delete(menuId);
      } else {
        newSet.add(menuId);
      }
      return newSet;
    });
  };

  // 类型映射
  const getTypeLabel = (type: number) => {
    switch(type) {
      case 1: return '目录';
      case 2: return '菜单';
      case 3: return '按钮';
      default: return '未知';
    }
  };

  if (loading) {
    return <div className="flex items-center justify-center h-64">加载中...</div>;
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-800">菜单权限管理</h1>
          <p className="text-gray-500 text-sm">配置系统导航菜单、权限编码及操作按钮。</p>
        </div>
        <button className="bg-emerald-600 hover:bg-emerald-700 text-white px-5 py-2.5 rounded-xl font-bold flex items-center shadow-lg transition-all active:scale-95">
          <i className="fa-solid fa-plus mr-2"></i> 新增目录/菜单
        </button>
      </div>

      <div className="bg-white rounded-3xl shadow-sm border border-gray-100 overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-gray-50 text-gray-400 font-bold uppercase border-b">
              <tr>
                <th className="px-6 py-4">菜单名称</th>
                <th className="px-6 py-4">图标</th>
                <th className="px-6 py-4">类型</th>
                <th className="px-6 py-4">权限编码</th>
                <th className="px-6 py-4 text-center">排序</th>
                <th className="px-6 py-4">状态</th>
                <th className="px-6 py-4 text-right">操作</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {treeMenus.map(menu => (
                <tr key={menu.id} className="hover:bg-emerald-50/20 transition-colors group">
                  <td className="px-6 py-4">
                     <div className="flex items-center" style={{ paddingLeft: `${menu.level * 24}px` }}>
                        {hasChildren(menu) ? (
                          <button 
                            onClick={() => toggleExpand(menu.id)}
                            className="mr-2 text-gray-400 hover:text-gray-600 w-4 h-4 flex items-center justify-center transition-transform"
                          >
                            <i className={`fa-solid ${expandedIds.has(menu.id) ? 'fa-chevron-down' : 'fa-chevron-right'}`}></i>
                          </button>
                        ) : (
                          <span className="mr-2 w-4"></span>
                        )}
                        <span className={`font-bold ${menu.type === 1 ? 'text-gray-800' : 'text-gray-600'}`}>{menu.name}</span>
                     </div>
                  </td>
                  <td className="px-6 py-4 text-gray-400">
                    {menu.icon ? <i className={`fa-solid ${menu.icon}`}></i> : '-'}
                  </td>
                  <td className="px-6 py-4">
                    <span className={`px-2 py-0.5 rounded text-[10px] font-bold ${
                      menu.type === 1 ? 'bg-blue-100 text-blue-700' :
                      menu.type === 2 ? 'bg-emerald-100 text-emerald-700' : 'bg-orange-100 text-orange-700'
                    }`}>
                      {getTypeLabel(menu.type)}
                    </span>
                  </td>
                  <td className="px-6 py-4 font-mono text-[10px] text-gray-400">{menu.code || '-'}</td>
                  <td className="px-6 py-4 text-center font-bold text-gray-600">{menu.sort}</td>
                  <td className="px-6 py-4">
                    <span className={`font-bold text-xs ${menu.status === 1 ? 'text-green-500' : 'text-red-500'}`}>
                      <i className={`fa-solid ${menu.status === 1 ? 'fa-check-circle' : 'fa-times-circle'} mr-1`}></i>
                      {menu.status === 1 ? '启用' : '禁用'}
                    </span>
                  </td>
                  <td className="px-6 py-4 text-right">
                    <button className="text-emerald-600 hover:underline font-bold text-xs uppercase">编辑</button>
                    <button className="ml-3 text-red-600 hover:underline font-bold text-xs uppercase">删除</button>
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

export default MenuManagementView;
