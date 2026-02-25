<template>
  <div class="prescription-list">
    <PageHeader :title="$t('cdr.prescriptions')" :subtitle="$t('cdr.prescriptionsDesc')" />

    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item :label="$t('cdr.patientName')">
          <el-input v-model="searchForm.patientName" :placeholder="$t('common.pleaseInput')" clearable />
        </el-form-item>
        <el-form-item :label="$t('cdr.empi')">
          <el-input v-model="searchForm.empi" :placeholder="$t('common.pleaseInput')" clearable />
        </el-form-item>
        <el-form-item :label="$t('cdr.prescriptionDate')">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            :range-separator="$t('common.to')"
            :start-placeholder="$t('common.startDate')"
            :end-placeholder="$t('common.endDate')"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">{{ $t('common.search') }}</el-button>
          <el-button @click="handleReset">{{ $t('common.reset') }}</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="prescriptionNo" :label="$t('cdr.prescriptionNo')" width="160" />
        <el-table-column prop="patientName" :label="$t('cdr.patientName')" width="100">
          <template #default="{ row }">
            {{ getPatientName(row.empi) }}
          </template>
        </el-table-column>
        <el-table-column prop="prescriptionDate" :label="$t('cdr.prescriptionDate')" width="160">
          <template #default="{ row }">
            {{ formatTime(row.prescriptionDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="deptName" :label="$t('cdr.department')" width="120" />
        <el-table-column prop="doctorName" :label="$t('cdr.doctor')" width="100" />
        <el-table-column :label="$t('cdr.drugList')" min-width="300">
          <template #default="{ row }">
            <div class="drug-list">
              <el-tag
                v-for="item in row.items.slice(0, 3)"
                :key="item.drugCode"
                size="small"
                class="drug-tag"
              >
                {{ item.drugName }} × {{ item.quantity }}{{ item.unit }}
              </el-tag>
              <el-tag v-if="row.items.length > 3" type="info" size="small">
                +{{ row.items.length - 3 }} {{ $t('cdr.moreDrugs') }}
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column :label="$t('common.operation')" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">
              {{ $t('common.view') }}
            </el-button>
            <el-button type="primary" link @click="setReminder(row)">
              {{ $t('cdr.setReminder') }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 处方详情弹窗 -->
    <el-dialog v-model="detailDialog.visible" :title="$t('cdr.prescriptionDetail')" width="700px">
      <el-descriptions :column="2" border v-if="detailDialog.data">
        <el-descriptions-item :label="$t('cdr.prescriptionNo')">{{ detailDialog.data.prescriptionNo }}</el-descriptions-item>
        <el-descriptions-item :label="$t('cdr.prescriptionDate')">{{ formatTime(detailDialog.data.prescriptionDate) }}</el-descriptions-item>
        <el-descriptions-item :label="$t('cdr.department')">{{ detailDialog.data.deptName }}</el-descriptions-item>
        <el-descriptions-item :label="$t('cdr.doctor')">{{ detailDialog.data.doctorName }}</el-descriptions-item>
      </el-descriptions>

      <h4 class="section-title">{{ $t('cdr.drugDetails') }}</h4>
      <el-table :data="detailDialog.data?.items" stripe border>
        <el-table-column prop="drugName" :label="$t('cdr.drugName')" min-width="150" />
        <el-table-column prop="specification" :label="$t('cdr.specification')" width="100" />
        <el-table-column prop="dosage" :label="$t('cdr.dosage')" width="80" />
        <el-table-column prop="unit" :label="$t('cdr.unit')" width="60" />
        <el-table-column prop="frequency" :label="$t('cdr.frequency')" width="100" />
        <el-table-column prop="usageMethod" :label="$t('cdr.usageMethod')" width="80" />
        <el-table-column prop="days" :label="$t('cdr.days')" width="60" />
        <el-table-column prop="quantity" :label="$t('cdr.quantity')" width="60" />
      </el-table>
    </el-dialog>

    <!-- 用药提醒弹窗 -->
    <el-dialog v-model="reminderDialog.visible" :title="$t('cdr.setReminder')" width="500px">
      <el-form :model="reminderForm" label-width="100px">
        <el-form-item :label="$t('cdr.reminderType')">
          <el-checkbox-group v-model="reminderForm.types">
            <el-checkbox label="app">{{ $t('cdr.appReminder') }}</el-checkbox>
            <el-checkbox label="sms">{{ $t('cdr.smsReminder') }}</el-checkbox>
            <el-checkbox label="phone">{{ $t('cdr.phoneReminder') }}</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item :label="$t('cdr.reminderTime')">
          <el-time-picker v-model="reminderForm.time" :placeholder="$t('cdr.selectTime')" />
        </el-form-item>
        <el-form-item :label="$t('cdr.reminderNote')">
          <el-input v-model="reminderForm.note" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reminderDialog.visible = false">{{ $t('common.cancel') }}</el-button>
        <el-button type="primary" @click="saveReminder">{{ $t('common.save') }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { cdrApi, type CdrPrescription } from '@/api/cdr'
import PageHeader from '@/components/common/PageHeader.vue'

const { t } = useI18n()

const loading = ref(false)
const tableData = ref<CdrPrescription[]>([])

const searchForm = reactive({
  patientName: '',
  empi: '',
  dateRange: [] as string[]
})

const pagination = reactive({
  page: 1,
  pageSize: 20,
  total: 0
})

const patientNameMap = ref<Record<string, string>>({})

const detailDialog = reactive({
  visible: false,
  data: null as CdrPrescription | null
})

const reminderDialog = reactive({
  visible: false,
  prescriptionId: ''
})

const reminderForm = reactive({
  types: ['app'] as string[],
  time: new Date(),
  note: ''
})

onMounted(async () => {
  await loadData()
})

async function loadData() {
  loading.value = true
  try {
    const response = await cdrApi.getPrescriptions({
      empi: searchForm.empi || undefined,
      page: pagination.page,
      pageSize: pagination.pageSize
    })
    tableData.value = response.data.list
    pagination.total = response.data.total
  } catch (error) {
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.page = 1
  loadData()
}

function handleReset() {
  Object.assign(searchForm, {
    patientName: '',
    empi: '',
    dateRange: []
  })
  handleSearch()
}

function viewDetail(row: CdrPrescription) {
  detailDialog.data = row
  detailDialog.visible = true
}

function setReminder(row: CdrPrescription) {
  reminderDialog.prescriptionId = row.prescriptionId
  reminderDialog.visible = true
  reminderForm.types = ['app']
  reminderForm.time = new Date()
  reminderForm.note = ''
}

async function saveReminder() {
  try {
    // TODO: 调用API保存提醒
    ElMessage.success(t('cdr.reminderSetSuccess'))
    reminderDialog.visible = false
  } catch (error) {
    ElMessage.error(t('messages.operationFailed'))
  }
}

function getPatientName(empi: string): string {
  return patientNameMap.value[empi] || empi
}

function formatTime(time: string): string {
  if (!time) return '-'
  return new Date(time).toLocaleString()
}
</script>

<style scoped>
.prescription-list {
  padding: 0;
}

.search-card {
  margin-bottom: 20px;
}

.drug-list {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.drug-tag {
  margin: 2px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.section-title {
  margin: 20px 0 12px;
  font-size: 15px;
  font-weight: 600;
}
</style>
