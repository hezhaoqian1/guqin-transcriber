<template>
   <div class="app-container">
      <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch">
         <el-form-item label="定弦名称" prop="name">
            <el-input v-model="queryParams.name" placeholder="请输入定弦名称" clearable style="width: 200px" @keyup.enter="handleQuery" />
         </el-form-item>
         <el-form-item label="状态" prop="status">
            <el-select v-model="queryParams.status" placeholder="状态" clearable style="width: 150px">
               <el-option label="正常" value="0" />
               <el-option label="停用" value="1" />
            </el-select>
         </el-form-item>
         <el-form-item>
            <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
            <el-button icon="Refresh" @click="resetQuery">重置</el-button>
         </el-form-item>
      </el-form>

      <el-row :gutter="10" class="mb8">
         <el-col :span="1.5">
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['guqin:tuning:add']">新增</el-button>
         </el-col>
         <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate" v-hasPermi="['guqin:tuning:edit']">修改</el-button>
         </el-col>
         <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete" v-hasPermi="['guqin:tuning:remove']">删除</el-button>
         </el-col>
         <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['guqin:tuning:export']">导出</el-button>
         </el-col>
         <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
      </el-row>

      <el-table v-loading="loading" :data="tuningList" @selection-change="handleSelectionChange">
         <el-table-column type="selection" width="55" align="center" />
         <el-table-column label="ID" align="center" prop="tuningId" width="60" />
         <el-table-column label="定弦名称" align="center" prop="name" width="120" />
         <el-table-column label="别名" align="center" prop="alias" width="150" />
         <el-table-column label="描述" align="center" prop="description" :show-overflow-tooltip="true" />
         <el-table-column label="弦位配置" align="center" min-width="300">
            <template #default="scope">
               <template v-if="scope.row.strings && scope.row.strings.length">
                  <el-tag v-for="s in scope.row.strings" :key="s.stringNumber" class="mr-1" size="small">
                     {{ s.stringNumber }}弦: {{ s.solfege }}({{ s.openPitch }})
                  </el-tag>
               </template>
               <span v-else class="text-gray-400">暂无</span>
            </template>
         </el-table-column>
         <el-table-column label="状态" align="center" prop="status" width="80">
            <template #default="scope">
               <el-tag :type="scope.row.status === '0' ? 'success' : 'danger'">{{ scope.row.status === '0' ? '正常' : '停用' }}</el-tag>
            </template>
         </el-table-column>
         <el-table-column label="操作" align="center" width="150" class-name="small-padding fixed-width">
            <template #default="scope">
               <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['guqin:tuning:edit']">修改</el-button>
               <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['guqin:tuning:remove']">删除</el-button>
            </template>
         </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

      <!-- 添加或修改定弦对话框 -->
      <el-dialog :title="title" v-model="open" width="700px" append-to-body>
         <el-form ref="tuningRef" :model="form" :rules="rules" label-width="100px">
            <el-form-item label="定弦名称" prop="name">
               <el-input v-model="form.name" placeholder="请输入定弦名称" />
            </el-form-item>
            <el-form-item label="别名" prop="alias">
               <el-input v-model="form.alias" placeholder="请输入别名" />
            </el-form-item>
            <el-form-item label="描述" prop="description">
               <el-input v-model="form.description" type="textarea" :rows="2" placeholder="请输入描述" />
            </el-form-item>
            <el-form-item label="状态" prop="status">
               <el-radio-group v-model="form.status">
                  <el-radio value="0">正常</el-radio>
                  <el-radio value="1">停用</el-radio>
               </el-radio-group>
            </el-form-item>

            <el-divider content-position="center">七弦配置</el-divider>
            <el-table :data="form.strings" :border="true" size="small">
               <el-table-column label="弦号" prop="stringNumber" width="70" align="center">
                  <template #default="scope">
                     <span style="font-weight: bold;">{{ scope.row.stringNumber }}</span>
                  </template>
               </el-table-column>
               <el-table-column label="散音音名 (如C3)" prop="openPitch">
                  <template #default="scope">
                     <el-input v-model="scope.row.openPitch" placeholder="如 C3" size="small" />
                  </template>
               </el-table-column>
               <el-table-column label="唱名 (如5)" prop="solfege">
                  <template #default="scope">
                     <el-input v-model="scope.row.solfege" placeholder="如 5" size="small" />
                  </template>
               </el-table-column>
               <el-table-column label="音名 (如C)" prop="noteName">
                  <template #default="scope">
                     <el-input v-model="scope.row.noteName" placeholder="如 C" size="small" />
                  </template>
               </el-table-column>
            </el-table>
         </el-form>
         <template #footer>
            <div class="dialog-footer">
               <el-button type="primary" @click="submitForm">确 定</el-button>
               <el-button @click="cancel">取 消</el-button>
            </div>
         </template>
      </el-dialog>
   </div>
</template>

<script setup name="Tuning">
import { listTuning, getTuning, addTuning, updateTuning, delTuning } from "@/api/guqin/tuning";

const { proxy } = getCurrentInstance();

const tuningList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");

function getDefaultStrings() {
   return [
      { stringNumber: 1, openPitch: 'C3', solfege: '5', noteName: 'C' },
      { stringNumber: 2, openPitch: 'D3', solfege: '6', noteName: 'D' },
      { stringNumber: 3, openPitch: 'F3', solfege: '1', noteName: 'F' },
      { stringNumber: 4, openPitch: 'G3', solfege: '2', noteName: 'G' },
      { stringNumber: 5, openPitch: 'A3', solfege: '3', noteName: 'A' },
      { stringNumber: 6, openPitch: 'C4', solfege: '5', noteName: 'c' },
      { stringNumber: 7, openPitch: 'D4', solfege: '6', noteName: 'd' },
   ];
}

const data = reactive({
   form: {},
   queryParams: {
      pageNum: 1,
      pageSize: 10,
      name: undefined,
      status: undefined,
   },
   rules: {
      name: [{ required: true, message: "定弦名称不能为空", trigger: "blur" }],
   },
});

const { queryParams, form, rules } = toRefs(data);

function getList() {
   loading.value = true;
   listTuning(queryParams.value).then(response => {
      tuningList.value = response.rows;
      total.value = response.total;
      loading.value = false;
   });
}

function cancel() {
   open.value = false;
   reset();
}

function reset() {
   form.value = {
      tuningId: undefined,
      name: undefined,
      alias: undefined,
      description: undefined,
      status: "0",
      strings: getDefaultStrings(),
   };
   proxy.resetForm("tuningRef");
}

function handleQuery() {
   queryParams.value.pageNum = 1;
   getList();
}

function resetQuery() {
   proxy.resetForm("queryRef");
   handleQuery();
}

function handleSelectionChange(selection) {
   ids.value = selection.map(item => item.tuningId);
   single.value = selection.length !== 1;
   multiple.value = !selection.length;
}

function handleAdd() {
   reset();
   open.value = true;
   title.value = "添加定弦";
}

function handleUpdate(row) {
   reset();
   const tuningId = row.tuningId || ids.value;
   getTuning(tuningId).then(response => {
      form.value = response.data;
      if (!form.value.strings || form.value.strings.length === 0) {
         form.value.strings = getDefaultStrings();
      }
      open.value = true;
      title.value = "修改定弦";
   });
}

function submitForm() {
   proxy.$refs["tuningRef"].validate(valid => {
      if (valid) {
         if (form.value.tuningId != undefined) {
            updateTuning(form.value).then(response => {
               proxy.$modal.msgSuccess("修改成功");
               open.value = false;
               getList();
            });
         } else {
            addTuning(form.value).then(response => {
               proxy.$modal.msgSuccess("新增成功");
               open.value = false;
               getList();
            });
         }
      }
   });
}

function handleDelete(row) {
   const tuningIds = row.tuningId || ids.value;
   proxy.$modal.confirm('是否确认删除定弦编号为"' + tuningIds + '"的数据项？').then(function () {
      return delTuning(tuningIds);
   }).then(() => {
      getList();
      proxy.$modal.msgSuccess("删除成功");
   }).catch(() => {});
}

/** 导出按钮操作 */
function handleExport() {
   proxy.download("guqin/tuning/export", {
      ...queryParams.value
   }, `tuning_${new Date().getTime()}.xlsx`);
}

getList();
</script>
