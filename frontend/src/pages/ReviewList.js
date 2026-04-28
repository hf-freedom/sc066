import React, { useState, useEffect } from 'react';
import { Table, Button, Tag, Modal, Form, Input, Rate, Select, message, Popconfirm, Space, Card, Descriptions } from 'antd';
import { PlusOutlined, ReloadOutlined, EyeOutlined, SafetyOutlined, StarOutlined, StarFilled } from '@ant-design/icons';
import { reviewApi, houseApi, bookingApi } from '../api';

const { Option } = Select;
const { TextArea } = Input;

function ReviewList() {
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState([]);
  const [houses, setHouses] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [modalVisible, setModalVisible] = useState(false);
  const [detailVisible, setDetailVisible] = useState(false);
  const [selectedReview, setSelectedReview] = useState(null);
  const [suspendedHouses, setSuspendedHouses] = useState([]);
  const [form] = Form.useForm();

  useEffect(() => {
    loadData();
    loadHouses();
    loadBookings();
    loadSuspendedHouses();
  }, []);

  const loadData = async () => {
    setLoading(true);
    try {
      const res = await reviewApi.getAll();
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

  const loadBookings = async () => {
    try {
      const res = await bookingApi.getAll();
      setBookings(res.data || []);
    } catch (error) {
      console.error('加载预订列表失败:', error);
    }
  };

  const loadSuspendedHouses = async () => {
    try {
      const res = await reviewApi.getBad();
      setSuspendedHouses(res.data || []);
    } catch (error) {
      console.error('加载暂停房源失败:', error);
    }
  };

  const getHouseName = (houseId) => {
    const house = houses.find(h => h.id === houseId);
    return house ? house.name : houseId;
  };

  const handleAdd = () => {
    form.resetFields();
    setModalVisible(true);
  };

  const handleView = (record) => {
    setSelectedReview(record);
    setDetailVisible(true);
  };

  const handleSubmit = async (values) => {
    try {
      await reviewApi.create(values);
      message.success('创建评价成功');
      setModalVisible(false);
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  const handleReinstate = async (houseId) => {
    try {
      await reviewApi.reinstateHouse(houseId, 'admin');
      message.success('房源恢复售卖成功');
      loadSuspendedHouses();
      loadHouses();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  const isBadReview = (rating) => {
    return rating <= 2;
  };

  const columns = [
    { title: '评价ID', dataIndex: 'id', key: 'id', width: 120 },
    { title: '订单号', dataIndex: 'bookingId', key: 'bookingId', width: 120 },
    { title: '房源', dataIndex: 'houseId', key: 'houseId', render: (id) => getHouseName(id) },
    { title: '客人姓名', dataIndex: 'guestName', key: 'guestName' },
    { 
      title: '评分', 
      dataIndex: 'rating', 
      key: 'rating',
      render: (rating) => (
        <Space>
          <Rate disabled value={rating} />
          {isBadReview(rating) && <Tag color="red">差评</Tag>}
        </Space>
      )
    },
    { title: '评价内容', dataIndex: 'content', key: 'content', ellipsis: true },
    { title: '评价时间', dataIndex: 'createdAt', key: 'createdAt' },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Button type="link" icon={<EyeOutlined />} onClick={() => handleView(record)}>查看</Button>
      ),
    },
  ];

  const suspendedColumns = [
    { title: '房源', dataIndex: 'houseId', key: 'houseId', render: (id) => getHouseName(id) },
    { 
      title: '评分', 
      dataIndex: 'rating', 
      key: 'rating',
      render: (rating) => (
        <Space>
          <Rate disabled value={rating} />
          <Tag color="red">差评</Tag>
        </Space>
      )
    },
    { title: '客人', dataIndex: 'guestName', key: 'guestName' },
    { title: '评价内容', dataIndex: 'content', key: 'content', ellipsis: true },
    { title: '评价时间', dataIndex: 'createdAt', key: 'createdAt' },
  ];

  return (
    <div>
      <Card
        title="评价管理"
        extra={
          <Space>
            <Button icon={<ReloadOutlined />} onClick={loadData}>刷新</Button>
            <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>新增评价</Button>
          </Space>
        }
        style={{ marginBottom: 24 }}
      >
        <Table columns={columns} dataSource={data} rowKey="id" loading={loading} scroll={{ x: 1200 }} pagination={{ pageSize: 10 }} />
      </Card>

      {suspendedHouses.length > 0 && (
        <Card
          title={
            <Space>
              <StarOutlined style={{ color: '#ff4d4f' }} />
              <span>差评房源（暂停售卖）</span>
            </Space>
          }
          style={{ marginBottom: 24, borderColor: '#ff4d4f' }}
        >
          <Table 
            columns={[
              ...suspendedColumns,
              {
                title: '操作',
                key: 'action',
                render: (_, record) => (
                  <Popconfirm title="确定恢复该房源的售卖资格?" onConfirm={() => handleReinstate(record.houseId)}>
                    <Button type="link" icon={<SafetyOutlined />}>恢复售卖</Button>
                  </Popconfirm>
                ),
              },
            ]} 
            dataSource={suspendedHouses} 
            rowKey="id" 
            pagination={false} 
          />
        </Card>
      )}

      <Modal
        title="新增评价"
        open={modalVisible}
        onCancel={() => setModalVisible(false)}
        onOk={() => form.submit()}
        width={600}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleSubmit}
        >
          <Form.Item name="bookingId" label="选择订单" rules={[{ required: true, message: '请选择订单' }]}>
            <Select placeholder="请选择订单">
              {bookings.map(b => (
                <Option key={b.id} value={b.id}>
                  {b.id} - {getHouseName(b.houseId)} - {b.guestName}
                </Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item name="guestName" label="客人姓名" rules={[{ required: true, message: '请输入客人姓名' }]}>
            <Input placeholder="请输入客人姓名" />
          </Form.Item>
          <Form.Item name="rating" label="评分" rules={[{ required: true, message: '请评分' }]}>
            <Rate />
          </Form.Item>
          <Form.Item name="content" label="评价内容">
            <TextArea rows={4} placeholder="请输入评价内容" />
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="评价详情"
        open={detailVisible}
        onCancel={() => setDetailVisible(false)}
        footer={null}
        width={600}
      >
        {selectedReview && (
          <Descriptions bordered column={1}>
            <Descriptions.Item label="评价ID">{selectedReview.id}</Descriptions.Item>
            <Descriptions.Item label="订单号">{selectedReview.bookingId}</Descriptions.Item>
            <Descriptions.Item label="房源">{getHouseName(selectedReview.houseId)}</Descriptions.Item>
            <Descriptions.Item label="客人姓名">{selectedReview.guestName}</Descriptions.Item>
            <Descriptions.Item label="评分">
              <Space>
                <Rate disabled value={selectedReview.rating} />
                {isBadReview(selectedReview.rating) && <Tag color="red">差评</Tag>}
              </Space>
            </Descriptions.Item>
            <Descriptions.Item label="评价内容">{selectedReview.content || '-'}</Descriptions.Item>
            <Descriptions.Item label="评价时间">{selectedReview.createdAt}</Descriptions.Item>
          </Descriptions>
        )}
      </Modal>
    </div>
  );
}

export default ReviewList;
