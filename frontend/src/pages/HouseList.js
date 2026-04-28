import React, { useState, useEffect } from 'react';
import { Table, Button, Tag, Modal, Form, Input, InputNumber, Select, message, Popconfirm, Space, Card, Descriptions } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, ReloadOutlined, EyeOutlined } from '@ant-design/icons';
import { houseApi, landlordApi } from '../api';

const { Option } = Select;
const { TextArea } = Input;

function HouseList() {
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState([]);
  const [landlords, setLandlords] = useState([]);
  const [modalVisible, setModalVisible] = useState(false);
  const [detailVisible, setDetailVisible] = useState(false);
  const [selectedHouse, setSelectedHouse] = useState(null);
  const [editingItem, setEditingItem] = useState(null);
  const [form] = Form.useForm();

  useEffect(() => {
    loadData();
    loadLandlords();
  }, []);

  const loadData = async () => {
    setLoading(true);
    try {
      const res = await houseApi.getAll();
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

  const handleAdd = () => {
    setEditingItem(null);
    form.resetFields();
    form.setFieldsValue({
      maxGuests: 2,
      cleaningDurationMinutes: 120,
      badReviewCount: 0,
    });
    setModalVisible(true);
  };

  const handleEdit = (record) => {
    setEditingItem(record);
    form.setFieldsValue(record);
    setModalVisible(true);
  };

  const handleView = (record) => {
    setSelectedHouse(record);
    setDetailVisible(true);
  };

  const handleDelete = async (id) => {
    try {
      await houseApi.delete(id);
      message.success('删除成功');
      loadData();
    } catch (error) {
      message.error('删除失败: ' + error.message);
    }
  };

  const handleSubmit = async (values) => {
    try {
      if (editingItem) {
        await houseApi.update(editingItem.id, values);
        message.success('更新成功');
      } else {
        await houseApi.create(values);
        message.success('创建成功');
      }
      setModalVisible(false);
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  const getLandlordName = (landlordId) => {
    const landlord = landlords.find(l => l.id === landlordId);
    return landlord ? landlord.name : landlordId;
  };

  const houseStatusMap = {
    AVAILABLE: { text: '可预订', color: 'green' },
    OCCUPIED: { text: '已入住', color: 'processing' },
    CLEANING: { text: '保洁中', color: 'orange' },
    UNDER_MAINTENANCE: { text: '维护中', color: 'warning' },
    SUSPENDED: { text: '暂停售卖', color: 'red' },
  };

  const columns = [
    { title: 'ID', dataIndex: 'id', key: 'id', width: 120 },
    { title: '房源名称', dataIndex: 'name', key: 'name' },
    { 
      title: '房东', 
      dataIndex: 'landlordId', 
      key: 'landlordId',
      render: (id) => getLandlordName(id)
    },
    { title: '房型', dataIndex: 'type', key: 'type' },
    { title: '最大入住人数', dataIndex: 'maxGuests', key: 'maxGuests' },
    { title: '保洁时长(分钟)', dataIndex: 'cleaningDurationMinutes', key: 'cleaningDurationMinutes' },
    { 
      title: '押金', 
      dataIndex: 'depositAmount', 
      key: 'depositAmount',
      render: (amount) => `¥${amount}`
    },
    { 
      title: '日租金', 
      dataIndex: 'dailyPrice', 
      key: 'dailyPrice',
      render: (price) => `¥${price}`
    },
    { 
      title: '状态', 
      dataIndex: 'status', 
      key: 'status',
      render: (status) => <Tag color={houseStatusMap[status].color}>{houseStatusMap[status].text}</Tag>
    },
    { title: '差评数', dataIndex: 'badReviewCount', key: 'badReviewCount' },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
          <Button type="link" icon={<EyeOutlined />} onClick={() => handleView(record)}>
            查看
          </Button>
          <Button type="link" icon={<EditOutlined />} onClick={() => handleEdit(record)}>
            编辑
          </Button>
          <Popconfirm title="确定要删除吗?" onConfirm={() => handleDelete(record.id)}>
            <Button type="link" danger icon={<DeleteOutlined />}>
              删除
            </Button>
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <div>
      <Card
        title="房源管理"
        extra={
          <Space>
            <Button icon={<ReloadOutlined />} onClick={loadData}>
              刷新
            </Button>
            <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>
              新增房源
            </Button>
          </Space>
        }
      >
        <Table
          columns={columns}
          dataSource={data}
          rowKey="id"
          loading={loading}
          scroll={{ x: 1800 }}
          pagination={{ pageSize: 10 }}
        />
      </Card>

      <Modal
        title={editingItem ? '编辑房源' : '新增房源'}
        open={modalVisible}
        onCancel={() => setModalVisible(false)}
        onOk={() => form.submit()}
        width={700}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleSubmit}
        >
          <Form.Item name="landlordId" label="房东" rules={[{ required: true, message: '请选择房东' }]}>
            <Select placeholder="请选择房东">
              {landlords.map(l => (
                <Option key={l.id} value={l.id}>{l.name}</Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item name="name" label="房源名称" rules={[{ required: true, message: '请输入房源名称' }]}>
            <Input placeholder="请输入房源名称" />
          </Form.Item>
          <Form.Item name="type" label="房型">
            <Select placeholder="请选择房型">
              <Option value="一居室">一居室</Option>
              <Option value="两居室">两居室</Option>
              <Option value="三居室">三居室</Option>
              <Option value="loft">loft</Option>
              <Option value="公寓">公寓</Option>
              <Option value="别墅">别墅</Option>
            </Select>
          </Form.Item>
          <Form.Item name="maxGuests" label="最大入住人数">
            <InputNumber min={1} max={20} style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="cleaningDurationMinutes" label="保洁时长(分钟)">
            <InputNumber min={30} max={480} style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="depositAmount" label="押金(元)">
            <InputNumber min={0} precision={2} style={{ width: '100%' }} addonAfter="元" />
          </Form.Item>
          <Form.Item name="dailyPrice" label="日租金(元)" rules={[{ required: true, message: '请输入日租金' }]}>
            <InputNumber min={0} precision={2} style={{ width: '100%' }} addonAfter="元" />
          </Form.Item>
          <Form.Item name="address" label="地址">
            <Input placeholder="请输入地址" />
          </Form.Item>
          <Form.Item name="description" label="描述">
            <TextArea rows={3} placeholder="请输入描述" />
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="房源详情"
        open={detailVisible}
        onCancel={() => setDetailVisible(false)}
        footer={null}
        width={700}
      >
        {selectedHouse && (
          <Descriptions bordered column={1}>
            <Descriptions.Item label="房源ID">{selectedHouse.id}</Descriptions.Item>
            <Descriptions.Item label="房源名称">{selectedHouse.name}</Descriptions.Item>
            <Descriptions.Item label="房东">{getLandlordName(selectedHouse.landlordId)}</Descriptions.Item>
            <Descriptions.Item label="房型">{selectedHouse.type}</Descriptions.Item>
            <Descriptions.Item label="最大入住人数">{selectedHouse.maxGuests}人</Descriptions.Item>
            <Descriptions.Item label="保洁时长">{selectedHouse.cleaningDurationMinutes}分钟</Descriptions.Item>
            <Descriptions.Item label="押金">¥{selectedHouse.depositAmount}</Descriptions.Item>
            <Descriptions.Item label="日租金">¥{selectedHouse.dailyPrice}</Descriptions.Item>
            <Descriptions.Item label="地址">{selectedHouse.address}</Descriptions.Item>
            <Descriptions.Item label="描述">{selectedHouse.description}</Descriptions.Item>
            <Descriptions.Item label="状态">
              <Tag color={houseStatusMap[selectedHouse.status].color}>{houseStatusMap[selectedHouse.status].text}</Tag>
            </Descriptions.Item>
            <Descriptions.Item label="差评数">{selectedHouse.badReviewCount}</Descriptions.Item>
            <Descriptions.Item label="创建时间">{selectedHouse.createdAt}</Descriptions.Item>
          </Descriptions>
        )}
      </Modal>
    </div>
  );
}

export default HouseList;
