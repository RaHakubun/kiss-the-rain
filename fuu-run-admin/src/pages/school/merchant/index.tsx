import { PageContainer } from '@ant-design/pro-layout';
import ProTable from '@ant-design/pro-table';
import type { ActionType, ProColumns } from '@ant-design/pro-table';
import {
  Button,
  Descriptions,
  Image,
  Input,
  message,
  Modal,
  Radio,
  Select,
  Space,
  Tag,
} from 'antd';
import type { RadioChangeEvent } from 'antd';
import React, { useCallback, useEffect, useRef, useState } from 'react';
import type { MerchantInfo } from '@/services/test-swagger/merchantAdminController';
import {
  approveMerchant,
  listMerchants,
  rejectMerchant,
} from '@/services/test-swagger/merchantAdminController';
import { list5 as listSchools } from '@/services/test-swagger/schoolController';

const statusOptions: { label: string; value: number }[] = [
  { label: '全部', value: -1 },
  { label: '待审核', value: 0 },
  { label: '已通过', value: 1 },
  { label: '已拒绝', value: 2 },
  { label: '已禁用', value: 3 },
];

const statusTagMap: Record<number, { text: string; color: string }> = {
  0: { text: '待审核', color: 'processing' },
  1: { text: '已通过', color: 'success' },
  2: { text: '已拒绝', color: 'error' },
  3: { text: '已禁用', color: 'default' },
};

const MerchantManagePage: React.FC = () => {
  const actionRef = useRef<ActionType>();
  const [selectedStatus, setSelectedStatus] = useState<number>(-1);
  const [selectedSchool, setSelectedSchool] = useState<number | undefined>();
  const [keyword, setKeyword] = useState<string>('');
  const [schoolOptions, setSchoolOptions] = useState<{ label: string; value: number }[]>([]);
  const [detailVisible, setDetailVisible] = useState(false);
  const [currentMerchant, setCurrentMerchant] = useState<MerchantInfo>();
  const [pendingActionId, setPendingActionId] = useState<number | undefined>();

  const fetchSchools = useCallback(async () => {
    try {
      const res = await listSchools({
        pageQuery: {
          pageSize: 999,
          pageNum: 1,
        },
        school: {},
      });
      if (res.code === 200) {
        const options = (res.rows || []).map((item) => ({
          label: item.name as string,
          value: item.id as number,
        }));
        setSchoolOptions(options);
      } else {
        message.error(res.msg || '获取校区列表失败');
      }
    } catch (error) {
      message.error('获取校区列表失败，请稍后重试');
    }
  }, []);

  useEffect(() => {
    fetchSchools();
  }, [fetchSchools]);

  const reloadTable = () => {
    actionRef.current?.reload();
  };

  const handleStatusChange = (event: RadioChangeEvent) => {
    const value = event.target.value as number;
    setSelectedStatus(value);
    setTimeout(() => reloadTable(), 0);
  };

  const handleSchoolChange = (value?: number) => {
    setSelectedSchool(value);
    setTimeout(() => reloadTable(), 0);
  };

  const handleSearch = (value: string) => {
    const next = value.trim();
    setKeyword(next);
    setTimeout(() => reloadTable(), 0);
  };

  const handleSearchChange = (event: React.ChangeEvent<HTMLInputElement>) => {
    const value = event.target.value;
    setKeyword(value);
    if (!value) {
      setTimeout(() => reloadTable(), 0);
    }
  };

  const callApprove = async (record: MerchantInfo) => {
    if (!record.id) return;
    setPendingActionId(record.id);
    try {
      const res = await approveMerchant(record.id);
      if (res.code === 200) {
        message.success('已通过该商家');
        reloadTable();
      } else {
        message.error(res.msg || '操作失败，请稍后重试');
      }
    } catch (error) {
      message.error('操作失败，请稍后重试');
    } finally {
      setPendingActionId(undefined);
    }
  };

  const callReject = async (record: MerchantInfo) => {
    if (!record.id) return;
    setPendingActionId(record.id);
    try {
      const res = await rejectMerchant(record.id);
      if (res.code === 200) {
        message.success('已驳回该商家');
        reloadTable();
      } else {
        message.error(res.msg || '操作失败，请稍后重试');
      }
    } catch (error) {
      message.error('操作失败，请稍后重试');
    } finally {
      setPendingActionId(undefined);
    }
  };

  const handleApprove = (record: MerchantInfo) => {
    if (pendingActionId === record.id) {
      return;
    }
    Modal.confirm({
      title: '确认通过该商家申请吗？',
      onOk: () => callApprove(record),
    });
  };

  const handleReject = (record: MerchantInfo) => {
    if (pendingActionId === record.id) {
      return;
    }
    Modal.confirm({
      title: '确认驳回该商家申请吗？',
      onOk: () => callReject(record),
    });
  };

  const columns: ProColumns<MerchantInfo>[] = [
    {
      title: '商家名称',
      dataIndex: 'name',
      render: (_, record) => (
        <Space>
          {record.logo ? (
            <Image
              src={record.logo}
              width={40}
              height={40}
              style={{ objectFit: 'cover', borderRadius: 8 }}
              preview={{ mask: <span>预览</span> }}
            />
          ) : null}
          <span>{record.name || '-'}</span>
        </Space>
      ),
    },
    {
      title: '所属校区',
      dataIndex: 'schoolId',
      render: (_, record) => schoolOptions.find((item) => item.value === record.schoolId)?.label || '-',
    },
    {
      title: '联系人',
      dataIndex: 'contactName',
      render: (_, record) => record.contactName || '-',
    },
    {
      title: '联系电话',
      dataIndex: 'contactPhone',
      render: (_, record) => record.contactPhone || '-',
    },
    {
      title: '状态',
      dataIndex: 'status',
      render: (_, record) => {
        if (record.status === undefined) {
          return '-';
        }
        const current = statusTagMap[record.status] || { text: '未知', color: 'default' };
        return <Tag color={current.color}>{current.text}</Tag>;
      },
    },
    {
      title: '更新时间',
      dataIndex: 'updateTime',
      valueType: 'dateTime',
    },
    {
      title: '操作',
      width: 180,
      valueType: 'option',
      render: (_, record) => {
        const actions = [
          <a
            key="detail"
            onClick={() => {
              setCurrentMerchant(record);
              setDetailVisible(true);
            }}
          >
            详情
          </a>,
        ];
        if (record.status === 0) {
          actions.push(
            <a key="approve" onClick={() => handleApprove(record)}>
              {pendingActionId === record.id ? '处理中...' : '通过'}
            </a>,
          );
          actions.push(
            <a
              key="reject"
              style={{ color: '#ff4d4f' }}
              onClick={() => handleReject(record)}
            >
              {pendingActionId === record.id ? '处理中...' : '驳回'}
            </a>,
          );
        }
        return actions;
      },
    },
  ];

  return (
    <PageContainer>
      <ProTable<MerchantInfo>
        rowKey="id"
        actionRef={actionRef}
        columns={columns}
        search={false}
        pagination={{
          showSizeChanger: true,
        }}
        toolBarRender={() => [
          <Radio.Group
            key="status"
            options={statusOptions}
            optionType="button"
            buttonStyle="solid"
            value={selectedStatus}
            onChange={handleStatusChange}
          />,
          <Select
            key="school"
            allowClear
            placeholder="选择校区"
            style={{ width: 200 }}
            options={schoolOptions}
            value={selectedSchool}
            onChange={handleSchoolChange}
          />,
          <Input.Search
            key="search"
            placeholder="搜索商家名称"
            allowClear
            value={keyword}
            onSearch={handleSearch}
            onChange={handleSearchChange}
          />,
          <Button key="reload" onClick={reloadTable}>
            刷新
          </Button>,
        ]}
        request={async (params) => {
          try {
            const res = await listMerchants({
              pageNum: params.current,
              pageSize: params.pageSize,
              status: selectedStatus === -1 ? undefined : selectedStatus,
              schoolId: selectedSchool,
              keyword: keyword.trim() ? keyword.trim() : undefined,
            });
            if (res.code === 200) {
              return {
                data: res.rows || [],
                success: true,
                total: res.total || 0,
              };
            }
            message.error(res.msg || '加载失败，请稍后重试');
          } catch (error) {
            message.error('加载失败，请稍后重试');
          }
          return {
            data: [],
            success: false,
            total: 0,
          };
        }}
      />

      <Modal
        open={detailVisible}
        title="商家详情"
        width={720}
        onCancel={() => setDetailVisible(false)}
        footer={null}
      >
        <Descriptions column={2} bordered size="small">
          <Descriptions.Item label="商家名称" span={2}>
            {currentMerchant?.name || '-'}
          </Descriptions.Item>
          <Descriptions.Item label="所属校区">
            {schoolOptions.find((item) => item.value === currentMerchant?.schoolId)?.label || '-'}
          </Descriptions.Item>
          <Descriptions.Item label="状态">
            {currentMerchant?.status !== undefined ? (
              <Tag color={statusTagMap[currentMerchant.status]?.color}>
                {statusTagMap[currentMerchant.status]?.text || '未知'}
              </Tag>
            ) : (
              '-'
            )}
          </Descriptions.Item>
          <Descriptions.Item label="联系人">
            {currentMerchant?.contactName || '-'}
          </Descriptions.Item>
          <Descriptions.Item label="联系电话">
            {currentMerchant?.contactPhone || '-'}
          </Descriptions.Item>
          <Descriptions.Item label="地址详情" span={2}>
            {currentMerchant?.addressDetail || '-'}
          </Descriptions.Item>
          <Descriptions.Item label="商家Logo" span={2}>
            {currentMerchant?.logo ? (
              <Image src={currentMerchant.logo} width={160} height={160} style={{ objectFit: 'cover' }} />
            ) : (
              '未上传'
            )}
          </Descriptions.Item>
          <Descriptions.Item label="营业执照">
            {currentMerchant?.businessLicenseUrl ? (
              <Image src={currentMerchant.businessLicenseUrl} width={160} height={160} />
            ) : (
              '未上传'
            )}
          </Descriptions.Item>
          <Descriptions.Item label="食品许可证">
            {currentMerchant?.foodLicenseUrl ? (
              <Image src={currentMerchant.foodLicenseUrl} width={160} height={160} />
            ) : (
              '未上传'
            )}
          </Descriptions.Item>
          <Descriptions.Item label="创建时间">
            {currentMerchant?.createTime || '-'}
          </Descriptions.Item>
          <Descriptions.Item label="更新时间">
            {currentMerchant?.updateTime || '-'}
          </Descriptions.Item>
        </Descriptions>
      </Modal>
    </PageContainer>
  );
};

export default MerchantManagePage;
