import React, { useState, useEffect } from 'react';
import { Table, Button, Tag, Modal, Form, Input, InputNumber, Select, message, Popconfirm, Space, Card } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, ReloadOutlined } from '@ant-design/icons';
import { landlordApi } from '../api';

const { Option } = Select;
const { TextArea } = Input;

function LandlordList() {
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState([]);
  const [modalVisible, setModalVisible] = useState(false);
  const [editingItem, setEditingItem] = useState(null);
  const [form] = Form.useForm();

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    setLoading(true);
    try {
      const res = await landlordApi.getAll();
      setData(res.data || []);
    } catch (error) {
      message.error('加载数据失败: ' + error.message);
    } finally {
      setLoading(false);
    }
  };

  const handleAdd = () => {
    setEditingItem(null);
    form.resetFields();
    form.setFieldsValue({
      splitRatio: 0.8,
      creditStatus: 'GOOD',
      pendingSettlementAmount: 0,
      settledAmount: 0,
    });
    setModalVisible(true);
  };

  const handleEdit = (record) => {
    setEditingItem(record);
    form.setFieldsValue(record);
    setModalVisible(true);
  };

  const handleDelete = async (id) => {
    try {
      await landlordApi.delete(id);
      message.success('删除成功');
      loadData();
    } catch (error) {
      message.error('删除失败: ' + error.message);
    }
  };

  const handleSubmit = async (values) => {
    try {
      if (editingItem) {
        await landlordApi.update(editingItem.id, values);
        message.success('更新成功');
      } else {
        await landlordApi.create(values);
        message.success('创建成功');
      }
      setModalVisible(false);
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  const creditStatusMap = {
    EXCELLENT: { text: '优秀', color: 'green' },
    GOOD: { text: '良好', color: 'blue' },
    FAIR: { text: '一般', color: 'orange' },
    POOR: { text: '较差', color: 'red' },
    BLACKLISTED: { text: '黑名单', color: 'red' },
  };

  const columns = [
    { title: 'ID', dataIndex: 'id', key: 'id', width: 120 },
    { title: '姓名', dataIndex: 'name', key: 'name' },
    { title: '电话', dataIndex: 'phone', key: 'phone' },
    { title: '邮箱', dataIndex: 'email', key: 'email' },
    { 
      title: '分账比例', 
      dataIndex: 'splitRatio', 
      key: 'splitRatio',
      render: (ratio) => `${(ratio * 100).toFixed(0)}%`
    },
    { title: '结算账户', dataIndex: 'settlementAccount', key: 'settlementAccount' },
    { 
      title: '信用状态', 
      dataIndex: 'creditStatus', 
      key: 'creditStatus',
      render: (status) => <Tag color={creditStatusMap[status].color}>{creditStatusMap[status].text}</Tag>
    },
    { 
      title: '待结算金额', 
      dataIndex: 'pendingSettlementAmount', 
      key: 'pendingSettlementAmount',
      render: (amount) => `¥${amount}`
    },
    { 
      title: '已结算金额', 
      dataIndex: 'settledAmount', 
      key: 'settledAmount',
      render: (amount) => `¥${amount}`
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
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
        title="房东管理"
        extra={
          <Space>
            <Button icon={<ReloadOutlined />} onClick={loadData}>
              刷新
            </Button>
            <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>
              新增房东
            </Button>
          </Space>
        }
      >
        <Table
          columns={columns}
          dataSource={data}
          rowKey="id"
          loading={loading}
          scroll={{ x: 1500 }}
          pagination={{ pageSize: 10 }}
        />
      </Card>

      <Modal
        title={editingItem ? '编辑房东' : '新增房东'}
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
          <Form.Item name="name" label="姓名" rules={[{ required: true, message: '请输入姓名' }]}>
            <Input placeholder="请输入姓名" />
          </Form.Item>
          <Form.Item name="phone" label="电话" rules={[{ required: true, message: '请输入电话' }]}>
            <Input placeholder="请输入电话" />
          </Form.Item>
          <Form.Item name="email" label="邮箱">
            <Input placeholder="请输入邮箱" />
          </Form.Item>
          <Form.Item name="idCard" label="身份证号">
            <Input placeholder="请输入身份证号" />
          </Form.Item>
          <Form.Item name="splitRatio" label="分账比例" rules={[{ required: true, message: '请输入分账比例' }]}>
            <InputNumber min={0} max={1} step={0.01} style={{ width: '100%' }} addonAfter="(如0.8表示80%)" />
          </Form.Item>
          <Form.Item name="settlementAccount" label="结算账户">
            <Input placeholder="请输入结算账户" />
          </Form.Item>
          <Form.Item name="settlementAccountName" label="账户名称">
            <Input placeholder="请输入账户名称" />
          </Form.Item>
          <Form.Item name="creditStatus" label="信用状态">
            <Select>
              <Option value="EXCELLENT">优秀</Option>
              <Option value="GOOD">良好</Option>
              <Option value="FAIR">一般</Option>
              <Option value="POOR">较差</Option>
              <Option value="BLACKLISTED">黑名单</Option>
            </Select>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
}

export default LandlordList;
