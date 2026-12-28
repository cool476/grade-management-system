<template>
  <el-card>
    <div class="toolbar">
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增班级</el-button>
    </div>
    <el-table :data="list" border stripe v-loading="loading">
      <el-table-column prop="className" label="班级名称" width="180" />
      <el-table-column prop="grade" label="入学年级" width="120" />
      <el-table-column prop="majorName" label="所属专业" width="200" />
      <el-table-column prop="headTeacherName" label="班主任" width="140" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="onDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑班级' : '新增班级'" width="480px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="班级名称"><el-input v-model="form.className" /></el-form-item>
        <el-form-item label="入学年级">
          <el-input-number v-model="form.grade" :min="2000" :max="2099" />
        </el-form-item>
        <el-form-item label="所属专业">
          <el-select v-model="form.majorId" placeholder="请选择专业" style="width: 100%">
            <el-option v-for="m in majors" :key="m.id" :label="m.majorName" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="班主任">
          <el-select v-model="form.headTeacherId" placeholder="请选择教师" style="width: 100%" clearable>
            <el-option v-for="t in teachers" :key="t.id" :label="t.realName" :value="t.id" />
          </el-select>
        </el-form-item>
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
import { listClazzes, addClazz, updateClazz, deleteClazz } from '../../api/clazz'
import { listMajors } from '../../api/major'
import { listTeachers } from '../../api/teacher'

const list = ref([])
const majors = ref([])
const teachers = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const form = ref({ id: null, className: '', grade: 2024, majorId: null, headTeacherId: null })

async function load() {
  loading.value = true
  try {
    const [c, m, t] = await Promise.all([listClazzes(), listMajors(), listTeachers()])
    list.value = c.data
    majors.value = m.data
    teachers.value = t.data
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  if (row) {
    form.value = { ...row }
  } else {
    form.value = { id: null, className: '', grade: 2024, majorId: null, headTeacherId: null }
  }
  dialogVisible.value = true
}

async function onSave() {
  if (form.value.id) {
    await updateClazz(form.value)
  } else {
    await addClazz(form.value)
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  load()
}

async function onDelete(row) {
  await ElMessageBox.confirm(`确认删除班级「${row.className}」？`, '提示', { type: 'warning' })
  await deleteClazz(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>
