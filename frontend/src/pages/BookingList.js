import React, { useState, useEffect } from 'react';
import { Table, Button, Tag, Modal, Form, Input, InputNumber, Select, DatePicker, message, Popconfirm, Space, Card, Descriptions, List, Divider, Alert } from 'antd';
import { PlusOutlined, ReloadOutlined, EyeOutlined, CheckCircleOutlined, LogoutOutlined, StopOutlined, QrcodeOutlined, ReloadOutlined as RefundOutlined, SafetyOutlined, ExclamationCircleOutlined, CheckCircleOutlined as CheckIcon, CloseCircleOutlined } from '@ant-design/icons';
import { bookingApi, houseApi } from '../api';

const { Option } = Select;
const { RangePicker } = DatePicker;

const deductionStatusMap = {
  PENDING: { text: '待审批', color: 'warning' },
  APPROVED: { text: '已批准', color: 'success' },
  REJECTED: { text: '已拒绝', color: 'error' },
};

function BookingList() {
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState([]);
  const [houses, setHouses] = useState([]);
  const [modalVisible, setModalVisible] = useState(false);
  const [detailVisible, setDetailVisible] = useState(false);
  const [checkInCodeModal, setCheckInCodeModal] = useState(false);
  const [selectedBooking, setSelectedBooking] = useState(null);
  const [checkInCode, setCheckInCode] = useState(null);
  const [deductionList, setDeductionList] = useState([]);
  const [form] = Form.useForm();

  useEffect(() => {
    loadData();
    loadHouses();
  }, []);

  const loadData = async () => {
    setLoading(true);
    try {
      const res = await bookingApi.getAll();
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

  const getDepositStatus = (record) => {
    if (record.status !== 'CHECKED_OUT') {
      return { text: '未处理', color: 'default' };
    }
    if (record.isDepositRefunded) {
      return { text: '已退还', color: 'success' };
    }
    return { text: '待退还', color: 'warning' };
  };

  const handleAdd = () => {
    form.resetFields();
    setModalVisible(true);
  };

  const handleView = (record) => {
    setSelectedBooking(record);
    setDetailVisible(true);
  };

  const handleSubmit = async (values) => {
    try {
      const [checkInDate, checkOutDate] = values.dateRange;
      const submitData = {
        ...values,
        checkInDate: checkInDate.format('YYYY-MM-DD'),
        checkOutDate: checkOutDate.format('YYYY-MM-DD'),
      };
      delete submitData.dateRange;
      
      await bookingApi.create(submitData);
      message.success('创建预订成功');
      setModalVisible(false);
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  const handleCheckIn = async (id) => {
    try {
      await bookingApi.checkIn(id);
      message.success('入住成功');
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  const handleCheckOut = async (id) => {
    try {
      await bookingApi.checkOut(id);
      message.success('退房成功，已自动生成保洁任务');
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  const handleCancel = async (id) => {
    try {
      await bookingApi.cancel(id);
      message.success('取消预订成功');
      loadData();
    } catch (error) {
      message.error('操作失败: ' + error.message);
    }
  };

  const handleGenerateCheckInCode = async (id) => {
    try {
      const res = await bookingApi.generateCheckInCode(id);
      setCheckInCode(res.data);
      setCheckInCodeModal(true);
    } catch (error) {
      message.error('生成入住码失败: ' + error.message);
    }
  };

  const handleRefund = (record) => {
    Modal.confirm({
      title: '订单退款',
      icon: <ExclamationCircleOutlined />,
      content: (
        <div>
          <p>订单金额: ¥{record.totalAmount}</p>
          <p>押金金额: ¥{record.depositAmount}</p>
          <Alert
            message="注意：入住后不允许订单退款，押金问题请通过'退还押金'功能处理"
            type="warning"
            showIcon
            style={{ marginTop: 16, marginBottom: 16 }}
          />
          <Form.Item
            label="退款金额"
            name="refundAmount"
            style={{ marginBottom: 0 }}
          >
            <InputNumber 
              style={{ width: 300 }} 
              min={0} 
              max={record.totalAmount} 
              precision={2} 
              addonAfter="元"
              defaultValue={record.totalAmount}
            />
          </Form.Item>
        </div>
      ),
      onOk: async () => {
        try {
          const formItems = document.querySelector('.ant-modal-content .ant-form-item-control-input-content input');
          const refundAmount = formItems ? parseFloat(formItems.value) : 0;
          await bookingApi.refund(record.id, refundAmount);
          message.success('退款成功');
          loadData();
        } catch (error) {
          message.error('退款失败: ' + error.message);
        }
      },
    });
  };

  const loadDeductions = async (bookingId) => {
    try {
      const res = await bookingApi.getBookingDepositDeductions(bookingId);
      setDeductionList(res.data || []);
      return res.data || [];
    } catch (error) {
      console.error('加载扣款单失败:', error);
      setDeductionList([]);
      return [];
    }
  };

  const handleRefundDeposit = async (record) => {
    const deductions = await loadDeductions(record.id);
    
    const pendingDeductions = deductions.filter(d => d.status === 'PENDING');
    const approvedDeductions = deductions.filter(d => d.status === 'APPROVED');
    const rejectedDeductions = deductions.filter(d => d.status === 'REJECTED');
    
    const totalApprovedAmount = approvedDeductions.reduce((sum, d) => sum + (d.deductionAmount || 0), 0);

    if (pendingDeductions.length > 0) {
      Modal.warning({
        title: '存在待审批的扣款单',
        icon: <ExclamationCircleOutlined />,
        content: (
          <div>
            <Alert
              message="该订单有待审批的扣款单，请先在'押金扣款'页面审批扣款单后再退还押金"
              type="warning"
              showIcon
              style={{ marginBottom: 16 }}
            />
            <List
              dataSource={deductions}
              renderItem={item => (
                <List.Item>
                  <Space>
                    <Tag color={deductionStatusMap[item.status]?.color}>
                      {deductionStatusMap[item.status]?.text}
                    </Tag>
                    <span>扣款金额: ¥{item.deductionAmount}</span>
                    <span>损坏描述: {item.damageDescription || '-'}</span>
                  </Space>
                </List.Item>
              )}
            />
          </div>
        ),
      });
      return;
    }

    Modal.confirm({
      title: '退还押金',
      icon: <SafetyOutlined />,
      content: (
        <div>
          <p><strong>押金总额:</strong> ¥{record.depositAmount}</p>
          
          {deductions.length > 0 && (
            <>
              <Divider orientation="left">相关扣款单</Divider>
              {approvedDeductions.length > 0 && (
                <div>
                  <p style={{ color: '#52c41a', marginBottom: 8 }}>
                    <CheckIcon /> 已批准的扣款（将自动从押金中扣除）:
                  </p>
                  <List
                    size="small"
                    dataSource={approvedDeductions}
                    renderItem={item => (
                      <List.Item>
                        <Space>
                          <Tag color="success">已批准</Tag>
                          <span>扣款: ¥{item.deductionAmount}</span>
                          <span style={{ color: '#666' }}>{item.damageDescription}</span>
                        </Space>
                      </List.Item>
                    )}
                  />
                  <Alert
                    message={`已批准扣款总额: ¥${totalApprovedAmount}，实际退还: ¥${record.depositAmount - totalApprovedAmount}`}
                    type="success"
                    showIcon
                    style={{ marginTop: 8, marginBottom: 16 }}
                  />
                </div>
              )}
              
              {rejectedDeductions.length > 0 && (
                <div style={{ marginTop: 8 }}>
                  <p style={{ color: '#ff4d4f', marginBottom: 8 }}>
                    <CloseCircleOutlined /> 已拒绝的扣款（不扣除）:
                  </p>
                  <List
                    size="small"
                    dataSource={rejectedDeductions}
                    renderItem={item => (
                      <List.Item>
                        <Space>
                          <Tag color="error">已拒绝</Tag>
                          <span>扣款: ¥{item.deductionAmount}</span>
                          <span style={{ color: '#666' }}>{item.damageDescription}</span>
                        </Space>
                      </List.Item>
                    )}
                  />
                </div>
              )}
            </>
          )}

          {totalApprovedAmount === 0 && (
            <div>
              <Alert
                message="没有已批准的扣款单，将全额退还押金"
                type="info"
                showIcon
                style={{ marginTop: 16, marginBottom: 16 }}
              />
            </div>
          )}
        </div>
      ),
      onOk: async () => {
        try {
          const deductedAmount = totalApprovedAmount;
          await bookingApi.refundDeposit(record.id, deductedAmount);
          const refundAmount = record.depositAmount - deductedAmount;
          if (deductedAmount > 0) {
            message.success(`押金退还成功，扣除已批准扣款¥${deductedAmount}，实际退还¥${refundAmount}`);
          } else {
            message.success(`押金退还成功，全额退还¥${refundAmount}`);
          }
          loadData();
        } catch (error) {
          message.error('押金退还失败: ' + error.message);
        }
      },
    });
  };

  const bookingStatusMap = {
    PENDING: { text: '待确认', color: 'warning' },
    CONFIRMED: { text: '已确认', color: 'success' },
    CHECKED_IN: { text: '已入住', color: 'processing' },
    CHECKED_OUT: { text: '已退房', color: 'default' },
    CANCELLED: { text: '已取消', color: 'error' },
    REFUNDED: { text: '已退款', color: 'error' },
  };

  const columns = [
    { title: '订单号', dataIndex: 'id', key: 'id', width: 120 },
    { title: '房源', dataIndex: 'houseId', key: 'houseId', render: (id) => getHouseName(id) },
    { title: '客人姓名', dataIndex: 'guestName', key: 'guestName' },
    { title: '客人电话', dataIndex: 'guestPhone', key: 'guestPhone' },
    { title: '入住日期', dataIndex: 'checkInDate', key: 'checkInDate' },
    { title: '退房日期', dataIndex: 'checkOutDate', key: 'checkOutDate' },
    { title: '晚数', dataIndex: 'nights', key: 'nights' },
    { title: '入住人数', dataIndex: 'guestCount', key: 'guestCount' },
    { title: '总金额', dataIndex: 'totalAmount', key: 'totalAmount', render: (a) => `¥${a}` },
    { 
      title: '押金', 
      dataIndex: 'depositAmount', 
      key: 'depositAmount', 
      render: (a, record) => (
        <Space direction="vertical" size={0}>
          <span>¥{a}</span>
          <Tag color={getDepositStatus(record).color}>{getDepositStatus(record).text}</Tag>
        </Space>
      )
    },
    { title: '状态', dataIndex: 'status', key: 'status', render: (s) => <Tag color={bookingStatusMap[s].color}>{bookingStatusMap[s].text}</Tag> },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space wrap>
          <Button type="link" icon={<EyeOutlined />} onClick={() => handleView(record)}>查看</Button>
          {record.status === 'CONFIRMED' && (
            <Button type="link" icon={<QrcodeOutlined />} onClick={() => handleGenerateCheckInCode(record.id)}>生成入住码</Button>
          )}
          {record.status === 'CONFIRMED' && (
            <Button type="link" icon={<CheckCircleOutlined />} onClick={() => handleCheckIn(record.id)}>入住</Button>
          )}
          {record.status === 'CHECKED_IN' && (
            <Button type="link" icon={<LogoutOutlined />} onClick={() => handleCheckOut(record.id)}>退房</Button>
          )}
          {record.status === 'CONFIRMED' && (
            <Popconfirm title="确定取消预订?" onConfirm={() => handleCancel(record.id)}>
              <Button type="link" danger icon={<StopOutlined />}>取消</Button>
            </Popconfirm>
          )}
          {record.status === 'CONFIRMED' && (
            <Button type="link" danger icon={<RefundOutlined />} onClick={() => handleRefund(record)}>订单退款</Button>
          )}
          {record.status === 'CHECKED_OUT' && !record.isDepositRefunded && (
            <Button type="link" icon={<SafetyOutlined />} onClick={() => handleRefundDeposit(record)}>退还押金</Button>
          )}
        </Space>
      ),
    },
  ];

  return (
    <div>
      <Card
        title="预订管理"
        extra={
          <Space>
            <Button icon={<ReloadOutlined />} onClick={loadData}>刷新</Button>
            <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>新增预订</Button>
          </Space>
        }
      >
        <Table columns={columns} dataSource={data} rowKey="id" loading={loading} scroll={{ x: 2200 }} pagination={{ pageSize: 10 }} />
      </Card>

      <Modal
        title="新增预订"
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
          <Form.Item name="houseId" label="选择房源" rules={[{ required: true, message: '请选择房源' }]}>
            <Select placeholder="请选择房源">
              {houses.map(h => (
                <Option key={h.id} value={h.id}>{h.name} - ¥{h.dailyPrice}/天 (押金: ¥{h.depositAmount})</Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item name="dateRange" label="入住/退房日期" rules={[{ required: true, message: '请选择日期' }]}>
            <RangePicker style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="guestName" label="客人姓名" rules={[{ required: true, message: '请输入客人姓名' }]}>
            <Input placeholder="请输入客人姓名" />
          </Form.Item>
          <Form.Item name="guestPhone" label="客人电话" rules={[{ required: true, message: '请输入客人电话' }]}>
            <Input placeholder="请输入客人电话" />
          </Form.Item>
          <Form.Item name="guestIdCard" label="客人身份证号">
            <Input placeholder="请输入客人身份证号" />
          </Form.Item>
          <Form.Item name="guestCount" label="入住人数" rules={[{ required: true, message: '请输入入住人数' }]}>
            <InputNumber min={1} max={20} style={{ width: '100%' }} />
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="预订详情"
        open={detailVisible}
        onCancel={() => setDetailVisible(false)}
        footer={null}
        width={800}
      >
        {selectedBooking && (
          <div>
            <Descriptions bordered column={1}>
              <Descriptions.Item label="订单号">{selectedBooking.id}</Descriptions.Item>
              <Descriptions.Item label="房源">{getHouseName(selectedBooking.houseId)}</Descriptions.Item>
              <Descriptions.Item label="客人姓名">{selectedBooking.guestName}</Descriptions.Item>
              <Descriptions.Item label="客人电话">{selectedBooking.guestPhone}</Descriptions.Item>
              <Descriptions.Item label="客人身份证">{selectedBooking.guestIdCard || '-'}</Descriptions.Item>
              <Descriptions.Item label="入住日期">{selectedBooking.checkInDate}</Descriptions.Item>
              <Descriptions.Item label="退房日期">{selectedBooking.checkOutDate}</Descriptions.Item>
              <Descriptions.Item label="入住晚数">{selectedBooking.nights}晚</Descriptions.Item>
              <Descriptions.Item label="入住人数">{selectedBooking.guestCount}人</Descriptions.Item>
              <Descriptions.Item label="日租金">¥{selectedBooking.roomRate}</Descriptions.Item>
              <Descriptions.Item label="总金额">¥{selectedBooking.totalAmount}</Descriptions.Item>
              <Descriptions.Item label="押金总额">¥{selectedBooking.depositAmount}</Descriptions.Item>
              <Descriptions.Item label="押金状态">
                <Tag color={getDepositStatus(selectedBooking).color}>{getDepositStatus(selectedBooking).text}</Tag>
              </Descriptions.Item>
              {selectedBooking.isDepositRefunded && (
                <>
                  <Descriptions.Item label="押金扣款金额">
                    ¥{selectedBooking.depositDeductedAmount || 0}
                  </Descriptions.Item>
                  <Descriptions.Item label="实际退还押金">
                    <span style={{ color: '#52c41a', fontWeight: 'bold' }}>
                      ¥{selectedBooking.depositRefundAmount || selectedBooking.depositAmount}
                    </span>
                  </Descriptions.Item>
                  <Descriptions.Item label="押金退还时间">
                    {selectedBooking.depositRefundedAt || '-'}
                  </Descriptions.Item>
                </>
              )}
              <Descriptions.Item label="订单状态">
                <Tag color={bookingStatusMap[selectedBooking.status].color}>{bookingStatusMap[selectedBooking.status].text}</Tag>
              </Descriptions.Item>
              {selectedBooking.isRefunded && (
                <>
                  <Descriptions.Item label="订单退款金额">
                    <span style={{ color: '#ff4d4f' }}>¥{selectedBooking.refundAmount}</span>
                  </Descriptions.Item>
                </>
              )}
              <Descriptions.Item label="创建时间">{selectedBooking.createdAt}</Descriptions.Item>
            </Descriptions>
          </div>
        )}
      </Modal>

      <Modal
        title="入住码"
        open={checkInCodeModal}
        onCancel={() => setCheckInCodeModal(false)}
        footer={[
          <Button key="ok" type="primary" onClick={() => setCheckInCodeModal(false)}>关闭</Button>,
        ]}
      >
        {checkInCode && (
          <div style={{ textAlign: 'center' }}>
            <div style={{ fontSize: 48, fontWeight: 'bold', color: '#1890ff', letterSpacing: 8, margin: '20px 0' }}>
              {checkInCode.code}
            </div>
            <p>有效期: {checkInCode.validFrom} 至 {checkInCode.validTo}</p>
            <p>状态: {checkInCode.isUsed ? '已使用' : '未使用'}</p>
          </div>
        )}
      </Modal>
    </div>
  );
}

export default BookingList;
