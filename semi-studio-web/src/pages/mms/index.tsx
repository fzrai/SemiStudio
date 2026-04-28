import { Row, Col, Card, Alert, Button, Statistic, Tabs } from 'antd';
import type { ProColumns } from '@ant-design/pro-components';
import { ProTable } from '@ant-design/pro-components';
import { InboxOutlined, WarningOutlined, SwapOutlined } from '@ant-design/icons';
import { useDemoData } from '../../hooks/useDemoData';
import { mmsDemoLots, mmsDemoConsumables, mmsDemoMovements, type Lot, type Consumable, type MovementLog } from '../../mock/mms';

const lotColumns: ProColumns<Lot>[] = [
  { title: 'Lot ID', dataIndex: 'lotId', key: 'lotId', width: 155, copyable: true },
  { title: 'Product', dataIndex: 'product', key: 'product', width: 140, ellipsis: true },
  { title: 'Qty', dataIndex: 'quantity', key: 'quantity', width: 55 },
  { title: 'Step', dataIndex: 'currentStep', key: 'currentStep', width: 140, ellipsis: true },
  { title: 'Equipment', dataIndex: 'equipmentId', key: 'equipmentId', width: 110 },
  { title: 'Status', dataIndex: 'status', key: 'status', width: 110, valueEnum: { Waiting: { text: 'Waiting', status: 'Default' }, Processing: { text: 'Processing', status: 'Processing' }, Hold: { text: 'Hold', status: 'Warning' }, Completed: { text: 'Completed', status: 'Success' }, Scrapped: { text: 'Scrapped', status: 'Error' } } },
  { title: 'Priority', dataIndex: 'priority', key: 'priority', width: 80 },
  { title: 'Due Date', dataIndex: 'dueDate', key: 'dueDate', width: 120, render: (_, r) => new Date(r.dueDate).toLocaleDateString() },
];

const consumableColumns: ProColumns<Consumable>[] = [
  { title: 'Item', dataIndex: 'itemName', key: 'itemName', width: 170, ellipsis: true },
  { title: 'Type', dataIndex: 'type', key: 'type', width: 110 },
  { title: 'Stock', dataIndex: 'stock', key: 'stock', width: 70 },
  { title: 'Min', dataIndex: 'minStock', key: 'minStock', width: 55 },
  { title: 'Unit', dataIndex: 'unit', key: 'unit', width: 55 },
  { title: 'Location', dataIndex: 'location', key: 'location', width: 140 },
  { title: 'Supplier', dataIndex: 'supplier', key: 'supplier', width: 130 },
  { title: 'Status', dataIndex: 'status', key: 'status', width: 90, valueEnum: { OK: { text: 'OK', status: 'Success' }, Low: { text: 'Low', status: 'Warning' }, Critical: { text: 'Critical', status: 'Error' } } },
];

const movementColumns: ProColumns<MovementLog>[] = [
  { title: 'Time', dataIndex: 'timestamp', key: 'timestamp', width: 170, render: (_, r) => new Date(r.timestamp).toLocaleString() },
  { title: 'Lot ID', dataIndex: 'lotId', key: 'lotId', width: 155, copyable: true },
  { title: 'From', dataIndex: 'fromLocation', key: 'fromLocation', width: 140 },
  { title: 'To', dataIndex: 'toLocation', key: 'toLocation', width: 140 },
  { title: 'Operator', dataIndex: 'operator', key: 'operator', width: 100 },
  { title: 'Qty', dataIndex: 'quantity', key: 'quantity', width: 55 },
];

export default function MmsOverview() {
  const { data: lots, loading, error, reload } = useDemoData<Lot[]>({ demoData: mmsDemoLots, fetchApi: async () => [] });
  const { data: consumables } = useDemoData<Consumable[]>({ demoData: mmsDemoConsumables, fetchApi: async () => [] });
  const { data: movements } = useDemoData<MovementLog[]>({ demoData: mmsDemoMovements, fetchApi: async () => [] });

  const onHold = (lots ?? []).filter((l) => l.status === 'Hold').length;
  const lowStock = (consumables ?? []).filter((c) => c.status !== 'OK').length;

  if (error) {
    return <Alert type="error" message="Failed to load MMS data" description={error.message} action={<Button onClick={reload}>Retry</Button>} />;
  }

  return (
    <div>
      <h3 style={{ marginBottom: 16 }}>MMS - Material Management System</h3>
      <Row gutter={[16, 16]} style={{ marginBottom: 16 }}>
        <Col xs={8}><Card><Statistic title="Total Lots" value={(lots ?? []).length} prefix={<InboxOutlined />} /></Card></Col>
        <Col xs={8}><Card><Statistic title="On Hold" value={onHold} prefix={<WarningOutlined />} valueStyle={{ color: onHold > 0 ? '#ff4d4f' : '#52c41a' }} /></Card></Col>
        <Col xs={8}><Card><Statistic title="Low Stock" value={lowStock} prefix={<SwapOutlined />} valueStyle={{ color: lowStock > 0 ? '#faad14' : '#52c41a' }} /></Card></Col>
      </Row>

      <Tabs items={[
        { key: 'lots', label: `Lots (${(lots ?? []).length})`, children: <ProTable<Lot> columns={lotColumns} dataSource={lots ?? undefined} loading={loading} rowKey="id" search={{ labelWidth: 'auto' }} pagination={{ pageSize: 10 }} toolBarRender={() => [<Button key="r" onClick={reload}>Refresh</Button>]} /> },
        { key: 'consumables', label: `Consumables (${(consumables ?? []).length})`, children: <ProTable<Consumable> columns={consumableColumns} dataSource={consumables ?? undefined} rowKey="id" search={{ labelWidth: 'auto' }} pagination={{ pageSize: 10 }} /> },
        { key: 'movements', label: `Movement Log (${(movements ?? []).length})`, children: <ProTable<MovementLog> columns={movementColumns} dataSource={movements ?? undefined} rowKey="id" search={{ labelWidth: 'auto' }} pagination={{ pageSize: 10 }} /> },
      ]} />
    </div>
  );
}
