import React, { useState, useEffect } from 'react';
import { Card, Row, Col, Statistic, Table, Tag, message, Spin } from 'antd';
import {
  HomeOutlined,
  UserOutlined,
  ScheduleOutlined,
  DeleteOutlined,
  MoneyCollectOutlined,
  StarOutlined,
} from '@ant-design/icons';
import { 
  houseApi, 
  landlordApi, 
  bookingApi, 
  cleaningTaskApi, 
  settlementApi,
  reviewApi 
} from '../api';

function Dashboard() {
  const [loading, setLoading] = useState(false);
  const [stats, setStats] = useState({
    houseCount: 0,
    landlordCount: 0,
    bookingCount: 0,
    pendingCleaningCount: 0,
    availableSettlementCount: 0,
    badReviewCount: 0,
  });
  const [recentBookings, setRecentBookings] = useState([]);
  const [pendingCleanings, setPendingCleanings] = useState([]);

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    setLoading(true);
    try {
      const [
        housesRes,
        landlordsRes,
        bookingsRes,
        pendingCleaningsRes,
        availableSettlementsRes,
        badReviewsRes,
      ] = await Promise.all([
        houseApi.getAll(),
        landlordApi.getAll(),
        bookingApi.getAll(),
        cleaningTaskApi.getPending(),
        settlementApi.getAvailable(),
        reviewApi.getBad(),
      ]);

      setStats({
        houseCount: housesRes.data?.length || 0,
        landlordCount: landlordsRes.data?.length || 0,
        bookingCount: bookingsRes.data?.length || 0,
        pendingCleaningCount: pendingCleaningsRes.data?.length || 0,
        availableSettlementCount: availableSettlementsRes.data?.length || 0,
        badReviewCount: badReviewsRes.data?.length || 0,
      });

      setRecentBookings(bookingsRes.data?.slice(-5) || []);
      setPendingCleanings(pendingCleaningsRes.data?.slice(0, 5) || []);
    } catch (error) {
      message.error('加载数据失败: ' + error.message);
    } finally {
      setLoading(false);
    }
  };

  const bookingStatusColors = {
    PENDING: 'warning',
    CONFIRMED: 'success',
    CHECKED_IN: 'processing',
    CHECKED_OUT: 'default',
    CANCELLED: 'error',
    REFUNDED: 'error',
  };

  const cleaningStatusColors = {
    PENDING: 'warning',
    IN_PROGRESS: 'processing',
    COMPLETED: 'success',
    CANCELLED: 'error',
  };

  const bookingColumns = [
    { title: '订单号', dataIndex: 'id', key: 'id', width: 150 },
    { title: '客人姓名', dataIndex: 'guestName', key: 'guestName' },
    { 
      title: '状态', 
      dataIndex: 'status', 
      key: 'status',
      render: (status) => <Tag color={bookingStatusColors[status]}>{status}</Tag>
    },
    { title: '入住日期', dataIndex: 'checkInDate', key: 'checkInDate' },
    { title: '退房日期', dataIndex: 'checkOutDate', key: 'checkOutDate' },
    { 
      title: '总金额', 
      dataIndex: 'totalAmount', 
      key: 'totalAmount',
      render: (amount) => `¥${amount}`
    },
  ];

  const cleaningColumns = [
    { title: '任务ID', dataIndex: 'id', key: 'id', width: 150 },
    { 
      title: '状态', 
      dataIndex: 'status', 
      key: 'status',
      render: (status) => <Tag color={cleaningStatusColors[status]}>{status}</Tag>
    },
    { title: '计划时间', dataIndex: 'scheduledTime', key: 'scheduledTime' },
  ];

  return (
    <Spin spinning={loading}>
      <Row gutter={[16, 16]}>
        <Col xs={24} sm={12} md={8} lg={6}>
          <Card>
            <Statistic
              title="房源数量"
              value={stats.houseCount}
              prefix={<HomeOutlined style={{ color: '#1890ff' }} />}
              valueStyle={{ color: '#1890ff' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} md={8} lg={6}>
          <Card>
            <Statistic
              title="房东数量"
              value={stats.landlordCount}
              prefix={<UserOutlined style={{ color: '#52c41a' }} />}
              valueStyle={{ color: '#52c41a' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} md={8} lg={6}>
          <Card>
            <Statistic
              title="预订总数"
              value={stats.bookingCount}
              prefix={<ScheduleOutlined style={{ color: '#722ed1' }} />}
              valueStyle={{ color: '#722ed1' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} md={8} lg={6}>
          <Card>
            <Statistic
              title="待保洁任务"
              value={stats.pendingCleaningCount}
              prefix={<DeleteOutlined style={{ color: '#faad14' }} />}
              valueStyle={{ color: '#faad14' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} md={8} lg={6}>
          <Card>
            <Statistic
              title="可结算订单"
              value={stats.availableSettlementCount}
              prefix={<MoneyCollectOutlined style={{ color: '#13c2c2' }} />}
              valueStyle={{ color: '#13c2c2' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} md={8} lg={6}>
          <Card>
            <Statistic
              title="差评数量"
              value={stats.badReviewCount}
              prefix={<StarOutlined style={{ color: '#ff4d4f' }} />}
              valueStyle={{ color: '#ff4d4f' }}
            />
          </Card>
        </Col>
      </Row>

      <Row gutter={[16, 16]} style={{ marginTop: 16 }}>
        <Col xs={24} lg={14}>
          <Card title="最近预订">
            <Table
              columns={bookingColumns}
              dataSource={recentBookings}
              rowKey="id"
              pagination={false}
              size="small"
            />
          </Card>
        </Col>
        <Col xs={24} lg={10}>
          <Card title="待保洁任务">
            <Table
              columns={cleaningColumns}
              dataSource={pendingCleanings}
              rowKey="id"
              pagination={false}
              size="small"
            />
          </Card>
        </Col>
      </Row>
    </Spin>
  );
}

export default Dashboard;
