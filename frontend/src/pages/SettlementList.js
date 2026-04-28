import React, { useState, useEffect } from 'react';
import { Table, Button, Tag, Modal, Descriptions, message, Popconfirm, Space, Card } from 'antd';
import { ReloadOutlined, EyeOutlined, MoneyCollectOutlined } from '@ant-design/icons';
import { settlementApi, houseApi, landlordApi } from '../api';

function SettlementList() {
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState([]);
  const [houses, setHouses] = useState([]);
  const [landlords, setLandlords] = useState([]);
  const [detailVisible, setDetailVisible] = useState(false);
  const [selectedSettlement, setSelectedSettlement] = useState(null);

  useEffect(() => {
    loadData();
    loadHouses();
    loadLandlords();
  }, []);

  const loadData = async () => {
    setLoading(true);
    try {
      const res = await settlementApi.getAll();
      setData(res.data || []);
    } catch (error) {
      message.error('加载数据失败: ' + error.message);
    } finally {
      setLoading(false);
    }
  };

  const loadHouses = async () => {
    try {
      const res = await houseApi.getAll();
      setHouses(res.data || []);
    } catch (error) {
      console.error('加载房源列表失败:', error);
    }
  };

  const loadLandlords = async () => {
    try {
      const res = await landlordApi.getAll();
      setLandlords(res.data || []);
    } catch (error) {
      console.error('加载房东列表失败:', error);
    }
  };

  const getHouseName = (houseId) => {
    const house = houses.find(h => h.id === houseId);
    return house ? house.name : houseId;
  };

  const getLandlordName = (landlordId) => {
    const landlord = landlords.find(l => l.id === landlordId);
    return landlord ? landlord.name : landlordId;
  };

  const handleView = (record) => {
    setSelectedSettlement(record);
    setDetailVisible(true);
  };

  const handleSettle = async (id) => {
    try {
      await settlementApi.settle(id);
      message.success('结算成功');
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  const settlementStatusMap = {
    PENDING: { text: '待结算', color: 'warning' },
    AVAILABLE: { text: '可结算', color: 'processing' },
    SETTLED: { text: '已结算', color: 'success' },
  };

  const columns = [
    { title: '结算单ID', dataIndex: 'id', key: 'id', width: 120 },
    { title: '订单号', dataIndex: 'bookingId', key: 'bookingId', width: 120 },
    { title: '房源', dataIndex: 'houseId', key: 'houseId', render: (id) => getHouseName(id) },
    { title: '房东', dataIndex: 'landlordId', key: 'landlordId', render: (id) => getLandlordName(id) },
    { title: '订单总额', dataIndex: 'totalAmount', key: 'totalAmount', render: (a) => `¥${a}` },
    { title: '平台服务费', dataIndex: 'platformFee', key: 'platformFee', render: (a) => `¥${a}` },
    { title: '房东所得', dataIndex: 'landlordAmount', key: 'landlordAmount', render: (a) => `¥${a}` },
    { title: '纠纷期结束', dataIndex: 'disputePeriodEnd', key: 'disputePeriodEnd' },
    { title: '结算时间', dataIndex: 'settledAt', key: 'settledAt', render: (t) => t || '-' },
    { title: '状态', dataIndex: 'status', key: 'status', render: (s) => <Tag color={settlementStatusMap[s].color}>{settlementStatusMap[s].text}</Tag> },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
          <Button type="link" icon={<EyeOutlined />} onClick={() => handleView(record)}>查看</Button>
          {record.status === 'AVAILABLE' && (
            <Popconfirm title="确定结算?" onConfirm={() => handleSettle(record.id)}>
              <Button type="link" icon={<MoneyCollectOutlined />} style={{ color: '#13c2c2' }}>结算</Button>
            </Popconfirm>
          )}
        </Space>
      ),
    },
  ];

  return (
    <div>
      <Card
        title="结算管理"
        extra={
          <Button icon={<ReloadOutlined />} onClick={loadData}>刷新</Button>
        }
      >
        <Table columns={columns} dataSource={data} rowKey="id" loading={loading} scroll={{ x: 1800 }} pagination={{ pageSize: 10 }} />
      </Card>

      <Modal
        title="结算单详情"
        open={detailVisible}
        onCancel={() => setDetailVisible(false)}
        footer={null}
        width={600}
      >
        {selectedSettlement && (
          <Descriptions bordered column={1}>
            <Descriptions.Item label="结算单ID">{selectedSettlement.id}</Descriptions.Item>
            <Descriptions.Item label="订单号">{selectedSettlement.bookingId}</Descriptions.Item>
            <Descriptions.Item label="房源">{getHouseName(selectedSettlement.houseId)}</Descriptions.Item>
            <Descriptions.Item label="房东">{getLandlordName(selectedSettlement.landlordId)}</Descriptions.Item>
            <Descriptions.Item label="订单总额">¥{selectedSettlement.totalAmount}</Descriptions.Item>
            <Descriptions.Item label="平台服务费">¥{selectedSettlement.platformFee}</Descriptions.Item>
            <Descriptions.Item label="房东所得">¥{selectedSettlement.landlordAmount}</Descriptions.Item>
            <Descriptions.Item label="纠纷期结束">{selectedSettlement.disputePeriodEnd}</Descriptions.Item>
            <Descriptions.Item label="状态">
              <Tag color={settlementStatusMap[selectedSettlement.status].color}>{settlementStatusMap[selectedSettlement.status].text}</Tag>
            </Descriptions.Item>
            <Descriptions.Item label="结算时间">{selectedSettlement.settledAt || '-'}</Descriptions.Item>
            <Descriptions.Item label="创建时间">{selectedSettlement.createdAt}</Descriptions.Item>
          </Descriptions>
        )}
      </Modal>
    </div>
  );
}

export default SettlementList;
