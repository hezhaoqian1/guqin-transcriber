<template>
   <div class="app-container">
      <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch">
         <el-form-item label="曲目名称" prop="title">
            <el-input v-model="queryParams.title" placeholder="请输入曲目名称" clearable style="width: 200px" @keyup.enter="handleQuery" />
         </el-form-item>
         <el-form-item label="朝代" prop="dynasty">
            <el-input v-model="queryParams.dynasty" placeholder="请输入朝代" clearable style="width: 150px" @keyup.enter="handleQuery" />
         </el-form-item>
         <el-form-item label="分类" prop="category">
            <el-select v-model="queryParams.category" placeholder="请选择分类" clearable style="width: 150px">
               <el-option v-for="item in categoryOptions" :key="item" :label="item" :value="item" />
            </el-select>
         </el-form-item>
         <el-form-item label="状态" prop="status">
            <el-select v-model="queryParams.status" placeholder="曲目状态" clearable style="width: 150px">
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
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['guqin:piece:add']">新增</el-button>
         </el-col>
         <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate" v-hasPermi="['guqin:piece:edit']">修改</el-button>
         </el-col>
         <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete" v-hasPermi="['guqin:piece:remove']">删除</el-button>
         </el-col>
         <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['guqin:piece:export']">导出</el-button>
         </el-col>
         <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
      </el-row>

      <el-table v-loading="loading" :data="pieceList" @selection-change="handleSelectionChange">
         <el-table-column type="selection" width="55" align="center" />
         <el-table-column label="曲目ID" align="center" prop="pieceId" width="80" />
         <el-table-column label="曲目名称" align="center" prop="title" :show-overflow-tooltip="true" />
         <el-table-column label="朝代" align="center" prop="dynasty" width="80" />
         <el-table-column label="作者" align="center" prop="author" width="120" :show-overflow-tooltip="true" />
         <el-table-column label="分类" align="center" prop="category" width="80" />
         <el-table-column label="难度" align="center" prop="difficulty" width="100">
            <template #default="scope">
               <el-rate v-model="scope.row.difficulty" disabled :max="5" />
            </template>
         </el-table-column>
         <el-table-column label="时长" align="center" prop="duration" width="80" />
         <el-table-column label="定弦" align="center" prop="tuning" width="100" />
         <el-table-column label="标签" align="center" prop="tags" width="180" :show-overflow-tooltip="true">
            <template #default="scope">
               <el-tag v-for="tag in (scope.row.tags || '').split(',').filter(t => t)" :key="tag" size="small" class="mr-1">{{ tag }}</el-tag>
            </template>
         </el-table-column>
         <el-table-column label="状态" align="center" prop="status" width="80">
            <template #default="scope">
               <el-tag :type="scope.row.status === '0' ? 'success' : 'danger'">{{ scope.row.status === '0' ? '正常' : '停用' }}</el-tag>
            </template>
         </el-table-column>
         <el-table-column label="创建时间" align="center" prop="createTime" width="160" />
         <el-table-column label="操作" align="center" width="150" class-name="small-padding fixed-width">
            <template #default="scope">
               <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['guqin:piece:edit']">修改</el-button>
               <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['guqin:piece:remove']">删除</el-button>
            </template>
         </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

      <!-- 添加或修改曲目对话框 -->
      <el-dialog :title="title" v-model="open" width="700px" append-to-body>
         <el-form ref="pieceRef" :model="form" :rules="rules" label-width="100px">
            <el-row>
               <el-col :span="12">
                  <el-form-item label="曲目名称" prop="title">
                     <el-input v-model="form.title" placeholder="请输入曲目名称" />
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item label="朝代" prop="dynasty">
                     <el-input v-model="form.dynasty" placeholder="请输入朝代" />
                  </el-form-item>
               </el-col>
            </el-row>
            <el-row>
               <el-col :span="12">
                  <el-form-item label="作者" prop="author">
                     <el-input v-model="form.author" placeholder="请输入作者" />
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item label="定弦" prop="tuning">
                     <el-input v-model="form.tuning" placeholder="请输入定弦" />
                  </el-form-item>
               </el-col>
            </el-row>
            <el-row>
               <el-col :span="12">
                  <el-form-item label="分类" prop="category">
                     <el-select v-model="form.category" placeholder="请选择分类">
                        <el-option v-for="item in categoryOptions" :key="item" :label="item" :value="item" />
                     </el-select>
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item label="难度" prop="difficulty">
                     <el-rate v-model="form.difficulty" :max="5" />
                  </el-form-item>
               </el-col>
            </el-row>
            <el-row>
               <el-col :span="12">
                  <el-form-item label="时长" prop="duration">
                     <el-input v-model="form.duration" placeholder="如 8:00" />
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item label="封面颜色" prop="coverColor">
                     <el-color-picker v-model="form.coverColor" />
                  </el-form-item>
               </el-col>
            </el-row>
            <el-form-item label="标签" prop="tags">
               <el-input v-model="form.tags" placeholder="多个标签用逗号分隔，如：经典,初学推荐" />
            </el-form-item>
            <el-form-item label="曲目简介" prop="description">
               <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入曲目简介" />
            </el-form-item>
            <el-form-item label="状态" prop="status">
               <el-radio-group v-model="form.status">
                  <el-radio value="0">正常</el-radio>
                  <el-radio value="1">停用</el-radio>
               </el-radio-group>
            </el-form-item>

            <el-divider content-position="center">版本信息</el-divider>
            <el-row :gutter="10" class="mb8">
               <el-col :span="1.5">
                  <el-button type="primary" icon="Plus" @click="handleAddVersion">添加版本</el-button>
               </el-col>
            </el-row>
            <el-table :data="form.versions" :border="true">
               <el-table-column label="序号" type="index" width="50" align="center" />
               <el-table-column label="版本名称" prop="versionName">
                  <template #default="scope">
                     <el-input v-model="scope.row.versionName" placeholder="如《琴谱谐声》版" />
                  </template>
               </el-table-column>
               <el-table-column label="琴派" prop="school" width="120">
                  <template #default="scope">
                     <el-input v-model="scope.row.school" placeholder="琴派" />
                  </template>
               </el-table-column>
               <el-table-column label="年份" prop="publishYear" width="100">
                  <template #default="scope">
                     <el-input v-model="scope.row.publishYear" placeholder="年份" />
                  </template>
               </el-table-column>
               <el-table-column label="操作" width="80" align="center">
                  <template #default="scope">
                     <el-button link type="primary" icon="Delete" @click="handleDeleteVersion(scope.$index)"></el-button>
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

<script setup name="Piece">
import { listPiece, getPiece, addPiece, updatePiece, delPiece } from "@/api/guqin/piece";

const { proxy } = getCurrentInstance();

const pieceList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");

const categoryOptions = ['山水', '花木', '送别', '自然', '人物', '边塞', '叙事', '修身'];

const data = reactive({
   form: {},
   queryParams: {
      pageNum: 1,
      pageSize: 10,
      title: undefined,
      dynasty: undefined,
      category: undefined,
      status: undefined,
   },
   rules: {
      title: [{ required: true, message: "曲目名称不能为空", trigger: "blur" }],
   },
});

const { queryParams, form, rules } = toRefs(data);

function getList() {
   loading.value = true;
   listPiece(queryParams.value).then(response => {
      pieceList.value = response.rows;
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
      pieceId: undefined,
      title: undefined,
      dynasty: undefined,
      author: undefined,
      tuning: "正调",
      category: undefined,
      difficulty: 1,
      duration: undefined,
      description: undefined,
      tags: undefined,
      coverColor: "#DEB887",
      status: "0",
      versions: [],
   };
   proxy.resetForm("pieceRef");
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
   ids.value = selection.map(item => item.pieceId);
   single.value = selection.length !== 1;
   multiple.value = !selection.length;
}

function handleAdd() {
   reset();
   open.value = true;
   title.value = "添加曲目";
}

function handleUpdate(row) {
   reset();
   const pieceId = row.pieceId || ids.value;
   getPiece(pieceId).then(response => {
      form.value = response.data;
      if (!form.value.versions) {
         form.value.versions = [];
      }
      open.value = true;
      title.value = "修改曲目";
   });
}

function handleAddVersion() {
   if (!form.value.versions) {
      form.value.versions = [];
   }
   form.value.versions.push({ versionName: '', school: '', publishYear: '' });
}

function handleDeleteVersion(index) {
   form.value.versions.splice(index, 1);
}

function submitForm() {
   proxy.$refs["pieceRef"].validate(valid => {
      if (valid) {
         if (form.value.pieceId != undefined) {
            updatePiece(form.value).then(response => {
               proxy.$modal.msgSuccess("修改成功");
               open.value = false;
               getList();
            });
         } else {
            addPiece(form.value).then(response => {
               proxy.$modal.msgSuccess("新增成功");
               open.value = false;
               getList();
            });
         }
      }
   });
}

function handleDelete(row) {
   const pieceIds = row.pieceId || ids.value;
   proxy.$modal.confirm('是否确认删除曲目编号为"' + pieceIds + '"的数据项？').then(function () {
      return delPiece(pieceIds);
   }).then(() => {
      getList();
      proxy.$modal.msgSuccess("删除成功");
   }).catch(() => {});
}

/** 导出按钮操作 */
function handleExport() {
   proxy.download("guqin/piece/export", {
      ...queryParams.value
   }, `piece_${new Date().getTime()}.xlsx`);
}

getList();
</script>
