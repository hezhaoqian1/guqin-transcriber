<template>
   <div class="app-container">
      <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch">
         <el-form-item label="指法字符" prop="charName">
            <el-input v-model="queryParams.charName" placeholder="请输入指法字符" clearable style="width: 150px" @keyup.enter="handleQuery" />
         </el-form-item>
         <el-form-item label="手型" prop="handType">
            <el-select v-model="queryParams.handType" placeholder="请选择手型" clearable style="width: 150px">
               <el-option label="右手" value="R" />
               <el-option label="左手" value="L" />
            </el-select>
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
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['guqin:technique:add']">新增</el-button>
         </el-col>
         <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate" v-hasPermi="['guqin:technique:edit']">修改</el-button>
         </el-col>
         <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete" v-hasPermi="['guqin:technique:remove']">删除</el-button>
         </el-col>
         <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['guqin:technique:export']">导出</el-button>
         </el-col>
         <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
      </el-row>

      <el-table v-loading="loading" :data="techniqueList" @selection-change="handleSelectionChange">
         <el-table-column type="selection" width="55" align="center" />
         <el-table-column label="ID" align="center" prop="techniqueId" width="60" />
         <el-table-column label="指法字符" align="center" prop="charName" width="100">
            <template #default="scope">
               <span style="font-size: 18px; font-family: 'KaiTi', serif; font-weight: bold;">{{ scope.row.charName }}</span>
            </template>
         </el-table-column>
         <el-table-column label="手型" align="center" prop="handType" width="80">
            <template #default="scope">
               <el-tag :type="scope.row.handType === 'R' ? 'danger' : 'success'">{{ scope.row.handType === 'R' ? '右手' : '左手' }}</el-tag>
            </template>
         </el-table-column>
         <el-table-column label="拼音" align="center" prop="pinyin" width="80" />
         <el-table-column label="手指/部位" align="center" prop="finger" width="120" />
         <el-table-column label="方向" align="center" prop="direction" width="100">
            <template #default="scope">
               {{ { inward: '向内', outward: '向外', both: '双向', mixed: '混合' }[scope.row.direction] || scope.row.direction }}
            </template>
         </el-table-column>
         <el-table-column label="中文描述" align="center" prop="description" :show-overflow-tooltip="true" />
         <el-table-column label="英文描述" align="center" prop="english" :show-overflow-tooltip="true" />
         <el-table-column label="状态" align="center" prop="status" width="80">
            <template #default="scope">
               <el-tag :type="scope.row.status === '0' ? 'success' : 'danger'">{{ scope.row.status === '0' ? '正常' : '停用' }}</el-tag>
            </template>
         </el-table-column>
         <el-table-column label="操作" align="center" width="150" class-name="small-padding fixed-width">
            <template #default="scope">
               <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['guqin:technique:edit']">修改</el-button>
               <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['guqin:technique:remove']">删除</el-button>
            </template>
         </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

      <!-- 添加或修改指法对话框 -->
      <el-dialog :title="title" v-model="open" width="600px" append-to-body>
         <el-form ref="techniqueRef" :model="form" :rules="rules" label-width="100px">
            <el-row>
               <el-col :span="12">
                  <el-form-item label="指法字符" prop="charName">
                     <el-input v-model="form.charName" placeholder="请输入指法字符" style="font-family: 'KaiTi', serif; font-size: 18px;" />
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item label="手型" prop="handType">
                     <el-radio-group v-model="form.handType">
                        <el-radio value="R">右手</el-radio>
                        <el-radio value="L">左手</el-radio>
                     </el-radio-group>
                  </el-form-item>
               </el-col>
            </el-row>
            <el-row>
               <el-col :span="12">
                  <el-form-item label="拼音" prop="pinyin">
                     <el-input v-model="form.pinyin" placeholder="请输入拼音" />
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item label="手指/部位" prop="finger">
                     <el-input v-model="form.finger" placeholder="请输入手指或部位" />
                  </el-form-item>
               </el-col>
            </el-row>
            <el-row>
               <el-col :span="12">
                  <el-form-item label="方向" prop="direction">
                     <el-select v-model="form.direction" placeholder="请选择方向" clearable>
                        <el-option label="向内" value="inward" />
                        <el-option label="向外" value="outward" />
                        <el-option label="双向" value="both" />
                        <el-option label="混合" value="mixed" />
                     </el-select>
                  </el-form-item>
               </el-col>
               <el-col :span="12">
                  <el-form-item label="技法类型" prop="position">
                     <el-select v-model="form.position" placeholder="请选择技法类型" clearable>
                        <el-option label="按弦" value="press" />
                        <el-option label="吟猱" value="vibrato" />
                        <el-option label="走位" value="slide" />
                        <el-option label="泛音" value="harmonic" />
                     </el-select>
                  </el-form-item>
               </el-col>
            </el-row>
            <el-form-item label="中文描述" prop="description">
               <el-input v-model="form.description" type="textarea" :rows="2" placeholder="请输入中文描述" />
            </el-form-item>
            <el-form-item label="英文描述" prop="english">
               <el-input v-model="form.english" placeholder="请输入英文描述" />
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

<script setup name="Technique">
import { listTechnique, getTechnique, addTechnique, updateTechnique, delTechnique } from "@/api/guqin/technique";

const { proxy } = getCurrentInstance();

const techniqueList = ref([]);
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
      pageSize: 20,
      charName: undefined,
      handType: undefined,
      status: undefined,
   },
   rules: {
      charName: [{ required: true, message: "指法字符不能为空", trigger: "blur" }],
      handType: [{ required: true, message: "手型不能为空", trigger: "change" }],
   },
});

const { queryParams, form, rules } = toRefs(data);

function getList() {
   loading.value = true;
   listTechnique(queryParams.value).then(response => {
      techniqueList.value = response.rows;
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
      techniqueId: undefined,
      charName: undefined,
      handType: "R",
      pinyin: undefined,
      finger: undefined,
      direction: undefined,
      position: undefined,
      description: undefined,
      english: undefined,
      status: "0",
      remark: undefined,
   };
   proxy.resetForm("techniqueRef");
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
   ids.value = selection.map(item => item.techniqueId);
   single.value = selection.length !== 1;
   multiple.value = !selection.length;
}

function handleAdd() {
   reset();
   open.value = true;
   title.value = "添加指法";
}

function handleUpdate(row) {
   reset();
   const techniqueId = row.techniqueId || ids.value;
   getTechnique(techniqueId).then(response => {
      form.value = response.data;
      open.value = true;
      title.value = "修改指法";
   });
}

function submitForm() {
   proxy.$refs["techniqueRef"].validate(valid => {
      if (valid) {
         if (form.value.techniqueId != undefined) {
            updateTechnique(form.value).then(response => {
               proxy.$modal.msgSuccess("修改成功");
               open.value = false;
               getList();
            });
         } else {
            addTechnique(form.value).then(response => {
               proxy.$modal.msgSuccess("新增成功");
               open.value = false;
               getList();
            });
         }
      }
   });
}

function handleDelete(row) {
   const techniqueIds = row.techniqueId || ids.value;
   proxy.$modal.confirm('是否确认删除指法编号为"' + techniqueIds + '"的数据项？').then(function () {
      return delTechnique(techniqueIds);
   }).then(() => {
      getList();
      proxy.$modal.msgSuccess("删除成功");
   }).catch(() => {});
}

/** 导出按钮操作 */
function handleExport() {
   proxy.download("guqin/technique/export", {
      ...queryParams.value
   }, `technique_${new Date().getTime()}.xlsx`);
}

getList();
</script>
