import React, { useState, useEffect } from 'react';
import { Table, Button, Tag, Modal, Form, Input, Switch, message, Popconfirm, Space, Card, Descriptions } from 'antd';
import { ReloadOutlined, EyeOutlined, PlayCircleOutlined, CheckCircleOutlined, StopOutlined } from '@ant-design/icons';
import { cleaningTaskApi, houseApi } from '../api';

const { TextArea } = Input;

function CleaningTaskList() {
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState([]);
  const [houses, setHouses] = useState([]);
  const [detailVisible, setDetailVisible] = useState(false);
  const [completeModalVisible, setCompleteModalVisible] = useState(false);
  const [selectedTask, setSelectedTask] = useState(null);
  const [form] = Form.useForm();

  useEffect(() => {
    loadData();
    loadHouses();
  }, []);

  const loadData = async () => {
    setLoading(true);
    try {
      const res = await cleaningTaskApi.getAll();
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
    setSelectedTask(record);
    setDetailVisible(true);
  };

  const handleStart = async (id) => {
    try {
      await cleaningTaskApi.start(id);
      message.success('开始保洁');
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  const handleCompleteClick = (record) => {
    setSelectedTask(record);
    form.resetFields();
    form.setFieldsValue({
      cleanerName: '',
      cleanerPhone: '',
      remarks: '',
      hasDamage: false,
      damageDescription: '',
      damageAmount: 0,
    });
    setCompleteModalVisible(true);
  };

  const handleComplete = async (values) => {
    try {
      await cleaningTaskApi.complete(selectedTask.id, values);
      message.success('完成保洁');
      setCompleteModalVisible(false);
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  const handleCancel = async (id) => {
    try {
      await cleaningTaskApi.cancel(id);
      message.success('取消保洁任务');
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  const cleaningStatusMap = {
    PENDING: { text: '待处理', color: 'warning' },
    IN_PROGRESS: { text: '进行中', color: 'processing' },
    COMPLETED: { text: '已完成', color: 'success' },
    CANCELLED: { text: '已取消', color: 'error' },
  };

  const columns = [
    { title: '任务ID', dataIndex: 'id', key: 'id', width: 120 },
    { title: '订单号', dataIndex: 'bookingId', key: 'bookingId', width: 120 },
    { title: '房源', dataIndex: 'houseId', key: 'houseId', render: (id) => getHouseName(id) },
    { title: '计划时间', dataIndex: 'scheduledTime', key: 'scheduledTime' },
    { title: '开始时间', dataIndex: 'startedAt', key: 'startedAt', render: (t) => t || '-' },
    { title: '完成时间', dataIndex: 'completedAt', key: 'completedAt', render: (t) => t || '-' },
    { title: '保洁员', dataIndex: 'cleanerName', key: 'cleanerName', render: (n) => n || '-' },
    { title: '保洁员电话', dataIndex: 'cleanerPhone', key: 'cleanerPhone', render: (p) => p || '-' },
    { 
      title: '是否有损坏', 
      dataIndex: 'hasDamage', 
      key: 'hasDamage',
      render: (d) => d ? <Tag color="red">是</Tag> : <Tag color="green">否</Tag>
    },
    { title: '状态', dataIndex: 'status', key: 'status', render: (s) => <Tag color={cleaningStatusMap[s].color}>{cleaningStatusMap[s].text}</Tag> },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space wrap>
          <Button type="link" icon={<EyeOutlined />} onClick={() => handleView(record)}>查看</Button>
          {record.status === 'PENDING' && (
            <Button type="link" icon={<PlayCircleOutlined />} onClick={() => handleStart(record.id)}>开始</Button>
          )}
          {['PENDING', 'IN_PROGRESS'].includes(record.status) && (
            <Button type="link" icon={<CheckCircleOutlined />} onClick={() => handleCompleteClick(record)}>完成</Button>
          )}
          {record.status !== 'COMPLETED' && (
            <Popconfirm title="确定取消保洁任务?" onConfirm={() => handleCancel(record.id)}>
              <Button type="link" danger icon={<StopOutlined />}>取消</Button>
            </Popconfirm>
          )}
        </Space>
      ),
    },
  ];

  return (
    <div>
      <Card
        title="保洁任务管理"
        extra={
          <Button icon={<ReloadOutlined />} onClick={loadData}>刷新</Button>
        }
      >
        <Table columns={columns} dataSource={data} rowKey="id" loading={loading} scroll={{ x: 1800 }} pagination={{ pageSize: 10 }} />
      </Card>

      <Modal
        title="保洁任务详情"
        open={detailVisible}
        onCancel={() => setDetailVisible(false)}
        footer={null}
        width={700}
      >
        {selectedTask && (
          <Descriptions bordered column={1}>
            <Descriptions.Item label="任务ID">{selectedTask.id}</Descriptions.Item>
            <Descriptions.Item label="订单号">{selectedTask.bookingId}</Descriptions.Item>
            <Descriptions.Item label="房源">{getHouseName(selectedTask.houseId)}</Descriptions.Item>
            <Descriptions.Item label="计划时间">{selectedTask.scheduledTime}</Descriptions.Item>
            <Descriptions.Item label="开始时间">{selectedTask.startedAt || '-'}</Descriptions.Item>
            <Descriptions.Item label="完成时间">{selectedTask.completedAt || '-'}</Descriptions.Item>
            <Descriptions.Item label="保洁员">{selectedTask.cleanerName || '-'}</Descriptions.Item>
            <Descriptions.Item label="保洁员电话">{selectedTask.cleanerPhone || '-'}</Descriptions.Item>
            <Descriptions.Item label="备注">{selectedTask.remarks || '-'}</Descriptions.Item>
            <Descriptions.Item label="是否有损坏">
              {selectedTask.hasDamage ? <Tag color="red">是</Tag> : <Tag color="green">否</Tag>}
            </Descriptions.Item>
            <Descriptions.Item label="损坏描述">{selectedTask.damageDescription || '-'}</Descriptions.Item>
            <Descriptions.Item label="状态">
              <Tag color={cleaningStatusMap[selectedTask.status].color}>{cleaningStatusMap[selectedTask.status].text}</Tag>
            </Descriptions.Item>
          </Descriptions>
        )}
      </Modal>

      <Modal
        title="完成保洁"
        open={completeModalVisible}
        onCancel={() => setCompleteModalVisible(false)}
        onOk={() => form.submit()}
        width={600}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleComplete}
        >
          <Form.Item name="cleanerName" label="保洁员姓名">
            <Input placeholder="请输入保洁员姓名" />
          </Form.Item>
          <Form.Item name="cleanerPhone" label="保洁员电话">
            <Input placeholder="请输入保洁员电话" />
          </Form.Item>
          <Form.Item name="remarks" label="备注">
            <TextArea rows={2} placeholder="请输入备注" />
          </Form.Item>
          <Form.Item name="hasDamage" label="是否发现物品损坏" valuePropName="checked">
            <Switch checkedChildren="是" unCheckedChildren="否" />
          </Form.Item>
          <Form.Item noStyle shouldUpdate={(prevValues, currentValues) => prevValues.hasDamage !== currentValues.hasDamage}>
            {({ getFieldValue }) => 
              getFieldValue('hasDamage') ? (
                <>
                  <Form.Item name="damageDescription" label="损坏描述">
                    <TextArea rows={2} placeholder="请描述损坏情况" />
                  </Form.Item>
                  <Form.Item name="damageAmount" label="损坏金额(元)">
                    <Input type="number" min={0} step={0.01} placeholder="请输入损坏金额" />
                  </Form.Item>
                </>
              ) : null
            }
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
}

export default CleaningTaskList;
