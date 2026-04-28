import React, { useState } from 'react';
import { Layout, Menu, theme } from 'antd';
import {
  HomeOutlined,
  UserOutlined,
  ShopOutlined,
  ScheduleOutlined,
  DeleteOutlined,
  MoneyCollectOutlined,
  StarOutlined,
  FileTextOutlined,
  DashboardOutlined,
} from '@ant-design/icons';
import { Routes, Route, useNavigate, useLocation } from 'react-router-dom';
import Dashboard from './pages/Dashboard';
import LandlordList from './pages/LandlordList';
import HouseList from './pages/HouseList';
import BookingList from './pages/BookingList';
import CleaningTaskList from './pages/CleaningTaskList';
import DepositDeductionList from './pages/DepositDeductionList';
import SettlementList from './pages/SettlementList';
import ReviewList from './pages/ReviewList';
import MonthlySettlementList from './pages/MonthlySettlementList';

const { Header, Sider, Content } = Layout;

const menuItems = [
  {
    key: '/',
    icon: <DashboardOutlined />,
    label: '仪表盘',
  },
  {
    key: '/landlords',
    icon: <UserOutlined />,
    label: '房东管理',
  },
  {
    key: '/houses',
    icon: <ShopOutlined />,
    label: '房源管理',
  },
  {
    key: '/bookings',
    icon: <ScheduleOutlined />,
    label: '预订管理',
  },
  {
    key: '/cleaning-tasks',
    icon: <DeleteOutlined />,
    label: '保洁任务',
  },
  {
    key: '/deposit-deductions',
    icon: <MoneyCollectOutlined />,
    label: '押金扣款',
  },
  {
    key: '/settlements',
    icon: <MoneyCollectOutlined />,
    label: '结算管理',
  },
  {
    key: '/reviews',
    icon: <StarOutlined />,
    label: '评价管理',
  },
  {
    key: '/monthly-settlements',
    icon: <FileTextOutlined />,
    label: '月度结算',
  },
];

function App() {
  const navigate = useNavigate();
  const location = useLocation();
  const [collapsed, setCollapsed] = useState(false);

  const {
    token: { colorBgContainer, borderRadiusLG },
  } = theme.useToken();

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Sider 
        collapsible 
        collapsed={collapsed} 
        onCollapse={(value) => setCollapsed(value)}
        theme="dark"
      >
        <div className="logo" style={{ 
          height: 64, 
          margin: 16, 
          display: 'flex', 
          alignItems: 'center', 
          justifyContent: 'center',
          color: '#fff',
          fontSize: collapsed ? 14 : 18,
          fontWeight: 'bold'
        }}>
          {collapsed ? '🏠' : '🏠 民宿托管系统'}
        </div>
        <Menu
          theme="dark"
          mode="inline"
          selectedKeys={[location.pathname]}
          items={menuItems}
          onClick={({ key }) => navigate(key)}
        />
      </Sider>
      <Layout>
        <Header style={{ 
          padding: '0 24px', 
          background: colorBgContainer,
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between'
        }}>
          <span style={{ fontSize: 18, fontWeight: 'bold' }}>
            {menuItems.find(item => item.key === location.pathname)?.label || '仪表盘'}
          </span>
          <span style={{ color: '#666' }}>管理员</span>
        </Header>
        <Content style={{ margin: '24px 16px', padding: 24, background: colorBgContainer, borderRadius: borderRadiusLG }}>
          <Routes>
            <Route path="/" element={<Dashboard />} />
            <Route path="/landlords" element={<LandlordList />} />
            <Route path="/houses" element={<HouseList />} />
            <Route path="/bookings" element={<BookingList />} />
            <Route path="/cleaning-tasks" element={<CleaningTaskList />} />
            <Route path="/deposit-deductions" element={<DepositDeductionList />} />
            <Route path="/settlements" element={<SettlementList />} />
            <Route path="/reviews" element={<ReviewList />} />
            <Route path="/monthly-settlements" element={<MonthlySettlementList />} />
          </Routes>
        </Content>
      </Layout>
    </Layout>
  );
}

export default App;
