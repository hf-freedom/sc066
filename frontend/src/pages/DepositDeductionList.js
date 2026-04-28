import React, { useState, useEffect } from 'react';
import { Table, Button, Tag, Modal, Descriptions, message, Popconfirm, Space, Card } from 'antd';
import { ReloadOutlined, EyeOutlined, CheckCircleOutlined, CloseCircleOutlined } from '@ant-design/icons';
import { depositDeductionApi, houseApi } from '../api';

function DepositDeductionList() {
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState([]);
  const [houses, setHouses] = useState([]);
  const [detailVisible, setDetailVisible] = useState(false);
  const [selectedDeduction, setSelectedDeduction] = useState(null);

  useEffect(() => {
    loadData();
    loadHouses();
  }, []);

  const loadData = async () => {
    setLoading(true);
    try {
      const res = await depositDeductionApi.getAll();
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

  const getHouseName = (houseId) => {
    const house = houses.find(h => h.id === houseId);
    return house ? house.name : houseId;
  };

  const handleView = (record) => {
    setSelectedDeduction(record);
    setDetailVisible(true);
  };

  const handleApprove = async (id) => {
    try {
      await depositDeductionApi.approve(id, 'admin');
      message.success('批准扣款单');
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  const handleReject = async (id) => {
    try {
      await depositDeductionApi.reject(id, 'admin');
      message.success('拒绝扣款单');
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  const deductionStatusMap = {
    PENDING: { text: '待审批', color: 'warning' },
    APPROVED: { text: '已批准', color: 'success' },
    REJECTED: { text: '已拒绝', color: 'error' },
  };

  const columns = [
    { title: '扣款单ID', dataIndex: 'id', key: 'id', width: 120 },
    { title: '订单号', dataIndex: 'bookingId', key: 'bookingId', width: 120 },
    { title: '房源', dataIndex: 'houseId', key: 'houseId', render: (id) => getHouseName(id) },
    { title: '保洁任务ID', dataIndex: 'cleaningTaskId', key: 'cleaningTaskId', width: 120 },
    { title: '损坏描述', dataIndex: 'damageDescription', key: 'damageDescription', ellipsis: true },
    { 
      title: '扣款金额', 
      dataIndex: 'deductionAmount', 
      key: 'deductionAmount',
      render: (amount) => `¥${amount}`
    },
    { title: '审批人', dataIndex: 'reviewedBy', key: 'reviewedBy', render: (r) => r || '-' },
    { title: '审批时间', dataIndex: 'reviewedAt', key: 'reviewedAt', render: (t) => t || '-' },
    { title: '状态', dataIndex: 'status', key: 'status', render: (s) => <Tag color={deductionStatusMap[s].color}>{deductionStatusMap[s].text}</Tag> },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
          <Button type="link" icon={<EyeOutlined />} onClick={() => handleView(record)}>查看</Button>
          {record.status === 'PENDING' && (
            <Popconfirm title="确定批准此扣款单?" onConfirm={() => handleApprove(record.id)}>
              <Button type="link" icon={<CheckCircleOutlined />} style={{ color: '#52c41a' }}>批准</Button>
            </Popconfirm>
          )}
          {record.status === 'PENDING' && (
            <Popconfirm title="确定拒绝此扣款单?" onConfirm={() => handleReject(record.id)}>
              <Button type="link" danger icon={<CloseCircleOutlined />}>拒绝</Button>
            </Popconfirm>
          )}
        </Space>
      ),
    },
  ];

  return (
    <div>
      <Card
        title="押金扣款管理"
        extra={
          <Button icon={<ReloadOutlined />} onClick={loadData}>刷新</Button>
        }
      >
        <Table columns={columns} dataSource={data} rowKey="id" loading={loading} scroll={{ x: 1600 }} pagination={{ pageSize: 10 }} />
      </Card>

      <Modal
        title="扣款单详情"
        open={detailVisible}
        onCancel={() => setDetailVisible(false)}
        footer={null}
        width={600}
      >
        {selectedDeduction && (
          <Descriptions bordered column={1}>
            <Descriptions.Item label="扣款单ID">{selectedDeduction.id}</Descriptions.Item>
            <Descriptions.Item label="订单号">{selectedDeduction.bookingId}</Descriptions.Item>
            <Descriptions.Item label="房源">{getHouseName(selectedDeduction.houseId)}</Descriptions.Item>
            <Descriptions.Item label="保洁任务ID">{selectedDeduction.cleaningTaskId}</Descriptions.Item>
            <Descriptions.Item label="损坏描述">{selectedDeduction.damageDescription}</Descriptions.Item>
            <Descriptions.Item label="扣款金额">¥{selectedDeduction.deductionAmount}</Descriptions.Item>
            <Descriptions.Item label="状态">
              <Tag color={deductionStatusMap[selectedDeduction.status].color}>{deductionStatusMap[selectedDeduction.status].text}</Tag>
            </Descriptions.Item>
            <Descriptions.Item label="审批人">{selectedDeduction.reviewedBy || '-'}</Descriptions.Item>
            <Descriptions.Item label="审批时间">{selectedDeduction.reviewedAt || '-'}</Descriptions.Item>
            <Descriptions.Item label="创建时间">{selectedDeduction.createdAt}</Descriptions.Item>
          </Descriptions>
        )}
      </Modal>
    </div>
  );
}

export default DepositDeductionList;
