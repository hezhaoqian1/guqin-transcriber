<template>
   <div class="app-container">
      <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch">
         <el-form-item label="琴派名称" prop="name">
            <el-input v-model="queryParams.name" placeholder="请输入琴派名称" clearable style="width: 200px" @keyup.enter="handleQuery" />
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
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['guqin:school:add']">新增</el-button>
         </el-col>
         <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate" v-hasPermi="['guqin:school:edit']">修改</el-button>
         </el-col>
         <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete" v-hasPermi="['guqin:school:remove']">删除</el-button>
         </el-col>
         <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['guqin:school:export']">导出</el-button>
         </el-col>
         <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
      </el-row>

      <el-table v-loading="loading" :data="schoolList" @selection-change="handleSelectionChange">
         <el-table-column type="selection" width="55" align="center" />
         <el-table-column label="琴派ID" align="center" prop="schoolId" width="80" />
         <el-table-column label="琴派名称" align="center" prop="name" width="120" />
         <el-table-column label="地区" align="center" prop="region" width="120" />
         <el-table-column label="创始人" align="center" prop="founder" width="100" />
         <el-table-column label="时期" align="center" prop="era" width="80" />
         <el-table-column label="风格特点" align="center" prop="style" :show-overflow-tooltip="true" />
         <el-table-column label="代表琴谱" align="center" prop="representative" :show-overflow-tooltip="true" />
         <el-table-column label="状态" align="center" prop="status" width="80">
            <template #default="scope">
               <el-tag :type="scope.row.status === '0' ? 'success' : 'danger'">{{ scope.row.status === '0' ? '正常' : '停用' }}</el-tag>
            </template>
         </el-table-column>
         <el-table-column label="操作" align="center" width="150" class-name="small-padding fixed-width">
            <template #default="scope">
               <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['guqin:school:edit']">修改</el-button>
               <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['guqin:school:remove']">删除</el-button>
            </template>
         </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

      <!-- 添加或修改琴派对话框 -->
      <el-dialog :title="title" v-model="open" width="600px" append-to-body>
         <el-form ref="schoolRef" :model="form" :rules="rules" label-width="100px">
            <el-form-item label="琴派名称" prop="name">
               <el-input v-model="form.name" placeholder="请输入琴派名称" />
            </el-form-item>
            <el-row>
               <el-col :span="12">
                  <el-form-item label="地区" prop="region">
                     <el-input v-model="form.region" placeholder="请输入地区" />
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item label="创始人" prop="founder">
                     <el-input v-model="form.founder" placeholder="请输入创始人" />
                  </el-form-item>
               </el-col>
            </el-row>
            <el-form-item label="时期" prop="era">
               <el-input v-model="form.era" placeholder="请输入时期，如：明末" />
            </el-form-item>
            <el-form-item label="风格特点" prop="style">
               <el-input v-model="form.style" type="textarea" :rows="2" placeholder="请输入风格特点" />
            </el-form-item>
            <el-form-item label="代表琴谱" prop="representative">
               <el-input v-model="form.representative" placeholder="请输入代表琴谱" />
            </el-form-item>
            <el-form-item label="状态" prop="status">
               <el-radio-group v-model="form.status">
                  <el-radio value="0">正常</el-radio>
                  <el-radio value="1">停用</el-radio>
               </el-radio-group>
            </el-form-item>
            <el-form-item label="备注" prop="remark">
               <el-input v-model="form.remark" type="textarea" placeholder="请输入备注" />
            </el-form-item>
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

<script setup name="School">
import { listSchool, getSchool, addSchool, updateSchool, delSchool } from "@/api/guqin/school";

const { proxy } = getCurrentInstance();

const schoolList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");

const data = reactive({
   form: {},
   queryParams: {
      pageNum: 1,
      pageSize: 10,
      name: undefined,
      status: undefined,
   },
   rules: {
      name: [{ required: true, message: "琴派名称不能为空", trigger: "blur" }],
   },
});

const { queryParams, form, rules } = toRefs(data);

function getList() {
   loading.value = true;
   listSchool(queryParams.value).then(response => {
      schoolList.value = response.rows;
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
      schoolId: undefined,
      name: undefined,
      region: undefined,
      founder: undefined,
      era: undefined,
      style: undefined,
      representative: undefined,
      status: "0",
      remark: undefined,
   };
   proxy.resetForm("schoolRef");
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
   ids.value = selection.map(item => item.schoolId);
   single.value = selection.length !== 1;
   multiple.value = !selection.length;
}

function handleAdd() {
   reset();
   open.value = true;
   title.value = "添加琴派";
}

function handleUpdate(row) {
   reset();
   const schoolId = row.schoolId || ids.value;
   getSchool(schoolId).then(response => {
      form.value = response.data;
      open.value = true;
      title.value = "修改琴派";
   });
}

function submitForm() {
   proxy.$refs["schoolRef"].validate(valid => {
      if (valid) {
         if (form.value.schoolId != undefined) {
            updateSchool(form.value).then(response => {
               proxy.$modal.msgSuccess("修改成功");
               open.value = false;
               getList();
            });
         } else {
            addSchool(form.value).then(response => {
               proxy.$modal.msgSuccess("新增成功");
               open.value = false;
               getList();
            });
         }
      }
   });
}

function handleDelete(row) {
   const schoolIds = row.schoolId || ids.value;
   proxy.$modal.confirm('是否确认删除琴派编号为"' + schoolIds + '"的数据项？').then(function () {
      return delSchool(schoolIds);
   }).then(() => {
      getList();
      proxy.$modal.msgSuccess("删除成功");
   }).catch(() => {});
}

/** 导出按钮操作 */
function handleExport() {
   proxy.download("guqin/school/export", {
      ...queryParams.value
   }, `school_${new Date().getTime()}.xlsx`);
}

getList();
</script>
