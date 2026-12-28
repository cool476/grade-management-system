<template>
  <el-card>
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="按工号/姓名搜索" clearable style="width: 220px" @keyup.enter="load" @clear="load" />
      <el-button type="primary" :icon="Search" @click="load">查询</el-button>
      <el-button type="success" :icon="Plus" @click="openDialog()">新增教师</el-button>
    </div>
    <el-table :data="list" border stripe v-loading="loading">
      <el-table-column prop="teacherNo" label="工号" width="120" />
      <el-table-column prop="realName" label="姓名" width="120" />
      <el-table-column prop="title" label="职称" width="120" />
      <el-table-column prop="department" label="所属院系" width="180" />
      <el-table-column prop="email" label="邮箱" width="200" />
      <el-table-column prop="phone" label="联系电话" width="140" />
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑教师' : '新增教师'" width="480px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="工号"><el-input v-model="form.teacherNo" :disabled="!!form.id" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item>
        <el-form-item label="职称">
          <el-select v-model="form.title" style="width: 100%">
            <el-option label="教授" value="教授" />
            <el-option label="副教授" value="副教授" />
            <el-option label="讲师" value="讲师" />
            <el-option label="助教" value="助教" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属院系"><el-input v-model="form.department" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="电话"><el-input v-model="form.phone" /></el-form-item>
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
import { Plus, Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { listTeachers, addTeacher, updateTeacher } from '../../api/teacher'

const list = ref([])
const keyword = ref('')
const loading = ref(false)
const dialogVisible = ref(false)
const form = ref({ id: null, teacherNo: '', realName: '', title: '讲师', department: '', email: '', phone: '' })

async function load() {
  loading.value = true
  try {
    const res = await listTeachers({ keyword: keyword.value })
    list.value = res.data
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  if (row) {
    form.value = { ...row }
  } else {
    form.value = { id: null, teacherNo: '', realName: '', title: '讲师', department: '', email: '', phone: '' }
  }
  dialogVisible.value = true
}

async function onSave() {
  if (form.value.id) {
    await updateTeacher(form.value)
  } else {
    await addTeacher(form.value)
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  load()
}

onMounted(load)
</script>
