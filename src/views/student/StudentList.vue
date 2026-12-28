<template>
  <el-card>
    <div class="toolbar">
      <el-select v-model="query.majorId" placeholder="专业" clearable style="width: 180px" @change="load">
        <el-option v-for="m in majors" :key="m.id" :label="m.majorName" :value="m.id" />
      </el-select>
      <el-select v-model="query.classId" placeholder="班级" clearable style="width: 180px" @change="load">
        <el-option v-for="c in clazzes" :key="c.id" :label="c.className" :value="c.id" />
      </el-select>
      <el-input v-model="query.keyword" placeholder="学号/姓名" clearable style="width: 180px" @keyup.enter="load" @clear="load" />
      <el-button type="primary" :icon="Search" @click="load">查询</el-button>
      <el-button type="success" :icon="Plus" @click="openDialog()">新增学生</el-button>
    </div>

    <el-table :data="list" border stripe v-loading="loading">
      <el-table-column prop="studentNo" label="学号" width="130" />
      <el-table-column prop="realName" label="姓名" width="110" />
      <el-table-column prop="gender" label="性别" width="80" />
      <el-table-column prop="majorName" label="专业" width="180" />
      <el-table-column prop="className" label="班级" width="140" />
      <el-table-column prop="enrollmentYear" label="入学年份" width="100" />
      <el-table-column prop="email" label="邮箱" width="190" />
      <el-table-column prop="phone" label="电话" width="130" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="onDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑学生' : '新增学生'" width="500px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="学号"><el-input v-model="form.studentNo" :disabled="!!form.id" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio label="男" />
            <el-radio label="女" />
          </el-radio-group>
        </el-form-item>
        <el-form-item label="专业">
          <el-select v-model="form.majorId" style="width: 100%">
            <el-option v-for="m in majors" :key="m.id" :label="m.majorName" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="班级">
          <el-select v-model="form.classId" style="width: 100%">
            <el-option v-for="c in clazzes" :key="c.id" :label="c.className" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="入学年份">
          <el-input-number v-model="form.enrollmentYear" :min="2000" :max="2099" />
        </el-form-item>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { listStudents, addStudent, updateStudent, deleteStudent } from '../../api/student'
import { listMajors } from '../../api/major'
import { listClazzes } from '../../api/clazz'

const list = ref([])
const majors = ref([])
const clazzes = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const query = ref({ majorId: null, classId: null, keyword: '' })
const form = ref({ id: null, studentNo: '', realName: '', gender: '男', majorId: null, classId: null, enrollmentYear: 2024, email: '', phone: '' })

async function load() {
  loading.value = true
  try {
    const res = await listStudents(query.value)
    list.value = res.data
  } finally {
    loading.value = false
  }
}

async function init() {
  const [m, c] = await Promise.all([listMajors(), listClazzes()])
  majors.value = m.data
  clazzes.value = c.data
  load()
}

function openDialog(row) {
  if (row) {
    form.value = { ...row }
  } else {
    form.value = { id: null, studentNo: '', realName: '', gender: '男', majorId: null, classId: null, enrollmentYear: 2024, email: '', phone: '' }
  }
  dialogVisible.value = true
}

async function onSave() {
  if (form.value.id) {
    await updateStudent(form.value)
  } else {
    await addStudent(form.value)
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  load()
}

async function onDelete(row) {
  await ElMessageBox.confirm(`确认删除学生「${row.realName}」？其成绩记录将一并删除。`, '提示', { type: 'warning' })
  await deleteStudent(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(init)
</script>
