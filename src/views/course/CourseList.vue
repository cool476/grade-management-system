<template>
  <el-card>
    <div class="toolbar">
      <el-select v-model="query.majorId" placeholder="专业" clearable style="width: 180px" @change="load">
        <el-option v-for="m in majors" :key="m.id" :label="m.majorName" :value="m.id" />
      </el-select>
      <el-input v-model="query.keyword" placeholder="课程代码/名称" clearable style="width: 200px" @keyup.enter="load" @clear="load" />
      <el-button type="primary" :icon="Search" @click="load">查询</el-button>
      <el-button type="success" :icon="Plus" @click="openDialog()">新增课程</el-button>
    </div>

    <el-table :data="list" border stripe v-loading="loading">
      <el-table-column prop="courseCode" label="课程代码" width="120" />
      <el-table-column prop="courseName" label="课程名称" width="180" />
      <el-table-column prop="credit" label="学分" width="80" />
      <el-table-column prop="hours" label="学时" width="80" />
      <el-table-column prop="courseType" label="类型" width="90" />
      <el-table-column prop="semester" label="学期" width="140" />
      <el-table-column prop="teacherName" label="授课教师" width="110" />
      <el-table-column prop="majorName" label="适用专业" width="170" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="onDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑课程' : '新增课程'" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="课程代码"><el-input v-model="form.courseCode" /></el-form-item>
        <el-form-item label="课程名称"><el-input v-model="form.courseName" /></el-form-item>
        <el-form-item label="学分"><el-input-number v-model="form.credit" :min="0.5" :max="10" :step="0.5" /></el-form-item>
        <el-form-item label="学时"><el-input-number v-model="form.hours" :min="1" :max="128" /></el-form-item>
        <el-form-item label="课程类型">
          <el-radio-group v-model="form.courseType">
            <el-radio label="必修" />
            <el-radio label="选修" />
          </el-radio-group>
        </el-form-item>
        <el-form-item label="学期"><el-input v-model="form.semester" placeholder="如 2025-2026-1" /></el-form-item>
        <el-form-item label="授课教师">
          <el-select v-model="form.teacherId" style="width: 100%">
            <el-option v-for="t in teachers" :key="t.id" :label="t.realName" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="适用专业">
          <el-select v-model="form.majorId" style="width: 100%">
            <el-option v-for="m in majors" :key="m.id" :label="m.majorName" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="课程简介"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { listCourses, addCourse, updateCourse, deleteCourse } from '../../api/course'
import { listMajors } from '../../api/major'
import { listTeachers } from '../../api/teacher'

const list = ref([])
const majors = ref([])
const teachers = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const query = ref({ majorId: null, keyword: '' })
const form = ref({ id: null, courseCode: '', courseName: '', credit: 3.0, hours: 48, courseType: '必修', semester: '2025-2026-1', teacherId: null, majorId: null, description: '' })

async function load() {
  loading.value = true
  try {
    const res = await listCourses(query.value)
    list.value = res.data
  } finally {
    loading.value = false
  }
}

async function init() {
  const [m, t] = await Promise.all([listMajors(), listTeachers()])
  majors.value = m.data
  teachers.value = t.data
  load()
}

function openDialog(row) {
  if (row) {
    form.value = { ...row }
  } else {
    form.value = { id: null, courseCode: '', courseName: '', credit: 3.0, hours: 48, courseType: '必修', semester: '2025-2026-1', teacherId: null, majorId: null, description: '' }
  }
  dialogVisible.value = true
}

async function onSave() {
  if (form.value.id) {
    await updateCourse(form.value)
  } else {
    await addCourse(form.value)
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  load()
}

async function onDelete(row) {
  await ElMessageBox.confirm(`确认删除课程「${row.courseName}」？其成绩记录将一并删除。`, '提示', { type: 'warning' })
  await deleteCourse(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(init)
</script>
