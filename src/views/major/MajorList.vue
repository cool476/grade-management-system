<template>
  <el-card>
    <div class="toolbar">
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增专业</el-button>
    </div>
    <el-table :data="list" border stripe v-loading="loading">
      <el-table-column prop="majorCode" label="专业代码" width="140" />
      <el-table-column prop="majorName" label="专业名称" width="200" />
      <el-table-column prop="college" label="所属学院" width="180" />
      <el-table-column prop="description" label="专业简介" show-overflow-tooltip />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="onDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑专业' : '新增专业'" width="480px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="专业代码"><el-input v-model="form.majorCode" /></el-form-item>
        <el-form-item label="专业名称"><el-input v-model="form.majorName" /></el-form-item>
        <el-form-item label="所属学院"><el-input v-model="form.college" /></el-form-item>
        <el-form-item label="专业简介"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="onSave">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listMajors, addMajor, updateMajor, deleteMajor } from '../../api/major'

const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const form = ref({ id: null, majorCode: '', majorName: '', college: '', description: '' })

async function load() {
  loading.value = true
  try {
    const res = await listMajors()
    list.value = res.data
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  if (row) {
    form.value = { ...row }
  } else {
    form.value = { id: null, majorCode: '', majorName: '', college: '', description: '' }
  }
  dialogVisible.value = true
}

async function onSave() {
  if (form.value.id) {
    await updateMajor(form.value)
  } else {
    await addMajor(form.value)
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  load()
}

async function onDelete(row) {
  await ElMessageBox.confirm(`确认删除专业「${row.majorName}」？`, '提示', { type: 'warning' })
  await deleteMajor(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>
