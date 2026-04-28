import React, { useState, useEffect } from 'react';
import { Table, Button, Tag, Modal, Form, InputNumber, Select, DatePicker, message, Popconfirm, Space, Card, Descriptions } from 'antd';
import { PlusOutlined, ReloadOutlined, EyeOutlined, FileTextOutlined } from '@ant-design/icons';
import { monthlySettlementApi, landlordApi } from '../api';
import dayjs from 'dayjs';

const { Option } = Select;
const { RangePicker } = DatePicker;

function MonthlySettlementList() {
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState([]);
  const [landlords, setLandlords] = useState([]);
  const [detailVisible, setDetailVisible] = useState(false);
  const [selectedSettlement, setSelectedSettlement] = useState(null);
  const [generating, setGenerating] = useState(false);

  useEffect(() => {
    loadData();
    loadLandlords();
  }, []);

  const loadData = async () => {
    setLoading(true);
    try {
      const res = await monthlySettlementApi.getAll();
      setData(res.data || []);
    } catch (error) {
      message.error('加载数据失败: ' + error.message);
    } finally {
      setLoading(false);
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

  const getLandlordName = (landlordId) => {
    const landlord = landlords.find(l => l.id === landlordId);
    return landlord ? landlord.name : landlordId;
  };

  const handleView = (record) => {
    setSelectedSettlement(record);
    setDetailVisible(true);
  };

  const handleGeneratePreviousMonth = async () => {
    setGenerating(true);
    try {
      await monthlySettlementApi.generatePreviousMonth();
      message.success('已触发生成上月月度结算单');
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    } finally {
      setGenerating(false);
    }
  };

  const handleGenerateAll = async () => {
    const previousMonth = dayjs().subtract(1, 'month');
    try {
      await monthlySettlementApi.generateAll(previousMonth.year(), previousMonth.month() + 1);
      message.success('已触发所有房东月度结算单生成');
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  const columns = [
    { title: '结算单ID', dataIndex: 'id', key: 'id', width: 120 },
    { title: '房东', dataIndex: 'landlordId', key: 'landlordId', render: (id) => getLandlordName(id) },
    { title: '年份', dataIndex: 'year', key: 'year' },
    { title: '月份', dataIndex: 'month', key: 'month' },
    { 
      title: '总营收', 
      dataIndex: 'totalRevenue', 
      key: 'totalRevenue',
      render: (amount) => `¥${amount}`
    },
    { 
      title: '平台服务费', 
      dataIndex: 'totalPlatformFee', 
      key: 'totalPlatformFee',
      render: (amount) => `¥${amount}`
    },
    { 
      title: '结算金额', 
      dataIndex: 'totalSettlementAmount', 
      key: 'totalSettlementAmount',
      render: (amount) => `¥${amount}`
    },
    { title: '结算单数量', dataIndex: 'settlementIds', key: 'settlementIds', render: (ids) => ids?.length || 0 },
    { title: '生成时间', dataIndex: 'createdAt', key: 'createdAt' },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Button type="link" icon={<EyeOutlined />} onClick={() => handleView(record)}>查看</Button>
      ),
    },
  ];

  return (
    <div>
      <Card
        title="月度结算管理"
        extra={
          <Space>
            <Button icon={<ReloadOutlined />} onClick={loadData}>刷新</Button>
            <Button icon={<FileTextOutlined />} onClick={handleGeneratePreviousMonth} loading={generating}>
              生成上月结算单
            </Button>
            <Button type="primary" icon={<PlusOutlined />} onClick={handleGenerateAll}>
              全部生成
            </Button>
          </Space>
        }
      >
        <Table columns={columns} dataSource={data} rowKey="id" loading={loading} scroll={{ x: 1400 }} pagination={{ pageSize: 10 }} />
      </Card>

      <Modal
        title="月度结算单详情"
        open={detailVisible}
        onCancel={() => setDetailVisible(false)}
        footer={null}
        width={700}
      >
        {selectedSettlement && (
          <Descriptions bordered column={1}>
            <Descriptions.Item label="结算单ID">{selectedSettlement.id}</Descriptions.Item>
            <Descriptions.Item label="房东">{getLandlordName(selectedSettlement.landlordId)}</Descriptions.Item>
            <Descriptions.Item label="结算周期">{selectedSettlement.year}年{selectedSettlement.month}月</Descriptions.Item>
            <Descriptions.Item label="总营收">
              <span style={{ color: '#52c41a', fontWeight: 'bold', fontSize: 16 }}>
                ¥{selectedSettlement.totalRevenue}
              </span>
            </Descriptions.Item>
            <Descriptions.Item label="平台服务费">
              <span style={{ color: '#faad14' }}>
                ¥{selectedSettlement.totalPlatformFee}
              </span>
            </Descriptions.Item>
            <Descriptions.Item label="房东结算金额">
              <span style={{ color: '#1890ff', fontWeight: 'bold', fontSize: 16 }}>
                ¥{selectedSettlement.totalSettlementAmount}
              </span>
            </Descriptions.Item>
            <Descriptions.Item label="包含结算单数量">{selectedSettlement.settlementIds?.length || 0}</Descriptions.Item>
            <Descriptions.Item label="包含结算单ID">
              {selectedSettlement.settlementIds?.join(', ') || '-'}
            </Descriptions.Item>
            <Descriptions.Item label="生成时间">{selectedSettlement.createdAt}</Descriptions.Item>
          </Descriptions>
        )}
      </Modal>
    </div>
  );
}

export default MonthlySettlementList;
