<script setup>
import { ref, reactive, computed, watch, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import { api, login, logout, session } from './api'

const user = ref(session())
const isAdmin = computed(() => user.value?.role === 'ADMIN')
const form = reactive({ username: '', password: '' })
const tab = ref('dashboard')
const rooms = ref([])
const devices = ref([])
const events = ref([])
const alerts = ref([])
const rules = ref([])
const rule = reactive({ roomId: null, metric: 'temperature', minValue: 18, maxValue: 30 })
const typeText = { THRESHOLD: '超出阈值', FLOOD: '异常发送', OFFLINE: '设备离线', DOOR_OPEN: '门长时间开启' }
const statusText = { NEW: '未处理', ACKNOWLEDGED: '处理中', RESOLVED: '已关闭' }
const metricText = { temperature: '温度', humidity: '湿度' }
const selected = ref(null)
const room = reactive({ name: '', location: '' })
const device = reactive({ roomId: null, code: '', type: 'TEMPERATURE' })
const chartEl = ref(null)
let chart = null
let timer = null

const roomName = id => rooms.value.find(r => r.id === id)?.name ?? id

async function run(action) {
  try { await action() } catch (e) { ElMessage.error(e.message) }
}

const doLogin = () => run(async () => {
  await login(form.username, form.password)
  user.value = session()
  form.password = ''
  await refresh()
})

function doLogout() {
  logout()
  location.reload()
}

async function refresh() {
  if (!user.value) return
  rooms.value = await api('/rooms')
  devices.value = await api('/devices')
  alerts.value = await api('/alerts')
  rules.value = await api('/rules')
  if (isAdmin.value) events.value = await api('/security-events')
  if (!devices.value.some(d => d.id === selected.value)) selected.value = devices.value[0]?.id ?? null
  await draw()
}

async function draw() {
  await nextTick()
  if (tab.value !== 'dashboard' || !chartEl.value || !selected.value) return
  const data = (await api(`/readings?deviceId=${selected.value}&limit=40`)).reverse()
  chart ??= echarts.init(chartEl.value)
  chart.resize()
  chart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: data.map(r => r.recordedAt.slice(11, 19)) },
    yAxis: { type: 'value', scale: true },
    series: [{ type: 'line', smooth: true, data: data.map(r => r.value) }]
  })
}

const addRoom = () => run(async () => {
  await api('/rooms', 'POST', room)
  Object.assign(room, { name: '', location: '' })
  await refresh()
})

const saveRule = () => run(async () => {
  await api('/rules', 'PUT', rule)
  ElMessage.success('阈值已保存')
  await refresh()
})

const setStatus = (row, status) => run(async () => {
  await api(`/alerts/${row.id}`, 'PATCH', { status })
  await refresh()
})

const showToken = token => ElMessageBox.alert(token, '设备令牌（只显示一次，请复制保存）')

const addDevice = () => run(async () => {
  const res = await api('/devices', 'POST', device)
  device.code = ''
  await showToken(res.token)
  await refresh()
})

const resetToken = d => run(async () => {
  await ElMessageBox.confirm(`确定为 ${d.code} 生成新令牌吗？旧令牌将失效。`)
    .then(async () => showToken((await api(`/devices/${d.id}/token`, 'POST')).token), () => {})
})

const remove = (path, label) => ElMessageBox.confirm(`确定删除 ${label} 吗？`)
  .then(() => run(async () => { await api(path, 'DELETE'); await refresh() }), () => {})

watch([selected, tab], () => run(draw))

onMounted(() => {
  run(refresh)
  timer = setInterval(() => refresh().catch(() => {}), 3000)
})
onUnmounted(() => clearInterval(timer))
</script>

<template>
  <el-card v-if="!user" style="max-width: 360px; margin: 80px auto">
    <h2>LabGuard 实验室监控系统</h2>
    <el-input v-model="form.username" placeholder="用户名" />
    <el-input v-model="form.password" type="password" placeholder="密码" style="margin: 12px 0" @keyup.enter="doLogin" />
    <el-button type="primary" @click="doLogin">登录</el-button>
  </el-card>

  <div v-else style="max-width: 1000px; margin: 0 auto; font-family: sans-serif">
    <h2>LabGuard <small>{{ user.sub }} ({{ user.role }})</small>
      <el-button style="float: right" @click="doLogout">退出登录</el-button>
    </h2>
    <el-tabs v-model="tab">
      <el-tab-pane label="监控面板" name="dashboard">
        <el-select v-model="selected" placeholder="选择设备" style="width: 240px">
          <el-option v-for="d in devices" :key="d.id" :value="d.id" :label="`${d.code} (${d.status === 'ONLINE' ? '在线' : '离线'})`" />
        </el-select>
        <div ref="chartEl" style="width: 100%; height: 360px"></div>
      </el-tab-pane>

      <el-tab-pane label="房间与设备" name="devices">
        <div v-if="isAdmin" style="display: flex; gap: 8px; margin-bottom: 8px">
          <el-input v-model="room.name" placeholder="房间名称" />
          <el-input v-model="room.location" placeholder="位置" />
          <el-button @click="addRoom">添加房间</el-button>
        </div>
        <el-table :data="rooms">
          <el-table-column prop="name" label="房间" />
          <el-table-column prop="location" label="位置" />
          <el-table-column v-if="isAdmin" label="操作">
            <template #default="{ row }">
              <el-button type="danger" link @click="remove(`/rooms/${row.id}`, row.name)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div v-if="isAdmin" style="display: flex; gap: 8px; margin: 16px 0 8px">
          <el-select v-model="device.roomId" placeholder="房间">
            <el-option v-for="r in rooms" :key="r.id" :value="r.id" :label="r.name" />
          </el-select>
          <el-input v-model="device.code" placeholder="设备编号，如 hum-01" />
          <el-select v-model="device.type">
            <el-option v-for="t in ['TEMPERATURE', 'HUMIDITY', 'DOOR']" :key="t" :value="t" />
          </el-select>
          <el-button type="primary" @click="addDevice">添加设备</el-button>
        </div>
        <el-table :data="devices">
          <el-table-column prop="code" label="编号" />
          <el-table-column label="房间"><template #default="{ row }">{{ roomName(row.roomId) }}</template></el-table-column>
          <el-table-column prop="type" label="类型" />
          <el-table-column label="状态">
            <template #default="{ row }">
              <el-tag :type="row.status === 'ONLINE' ? 'success' : 'info'">{{ row.status === 'ONLINE' ? '在线' : '离线' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column v-if="isAdmin" label="操作">
            <template #default="{ row }">
              <el-button link @click="resetToken(row)">新令牌</el-button>
              <el-button type="danger" link @click="remove(`/devices/${row.id}`, row.code)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane :label="`告警（${alerts.filter(a => a.status !== 'RESOLVED').length}）`" name="alerts">
        <el-table :data="alerts">
          <el-table-column label="时间"><template #default="{ row }">{{ row.createdAt.replace('T', ' ') }}</template></el-table-column>
          <el-table-column prop="deviceCode" label="设备" />
          <el-table-column label="类型"><template #default="{ row }">{{ typeText[row.type] }}</template></el-table-column>
          <el-table-column prop="value" label="数值" />
          <el-table-column label="状态"><template #default="{ row }">{{ statusText[row.status] }}</template></el-table-column>
          <el-table-column v-if="isAdmin" label="操作">
            <template #default="{ row }">
              <el-button v-if="row.status === 'NEW'" link @click="setStatus(row, 'ACKNOWLEDGED')">确认</el-button>
              <el-button v-if="row.status === 'ACKNOWLEDGED'" link @click="setStatus(row, 'RESOLVED')">关闭</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="阈值设置" name="rules">
        <div v-if="isAdmin" style="display: flex; gap: 8px; margin-bottom: 8px">
          <el-select v-model="rule.roomId" placeholder="房间">
            <el-option v-for="r in rooms" :key="r.id" :value="r.id" :label="r.name" />
          </el-select>
          <el-select v-model="rule.metric">
            <el-option v-for="(text, key) in metricText" :key="key" :value="key" :label="text" />
          </el-select>
          <el-input-number v-model="rule.minValue" style="width: 160px; flex-shrink: 0" />
          <el-input-number v-model="rule.maxValue" style="width: 160px; flex-shrink: 0" />
          <el-button type="primary" @click="saveRule">保存</el-button>
        </div>
        <el-table :data="rules">
          <el-table-column label="房间"><template #default="{ row }">{{ roomName(row.roomId) }}</template></el-table-column>
          <el-table-column label="指标"><template #default="{ row }">{{ metricText[row.metric] }}</template></el-table-column>
          <el-table-column prop="minValue" label="最小值" />
          <el-table-column prop="maxValue" label="最大值" />
        </el-table>
      </el-tab-pane>

      <el-tab-pane v-if="isAdmin" label="安全日志" name="security">
        <el-table :data="events">
          <el-table-column prop="createdAt" label="时间" />
          <el-table-column prop="deviceCode" label="设备" />
          <el-table-column prop="type" label="事件类型" />
          <el-table-column prop="detail" label="详情" />
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>
