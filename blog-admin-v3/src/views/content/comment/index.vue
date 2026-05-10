<template>
  <div class="page-container">
    <el-card class="page-search" shadow="never">
      <el-form ref="queryFormRef" :model="queryParams" :inline="true">
        <el-form-item label="关键字" prop="content">
          <el-input
            v-model="queryParams.content"
            placeholder="评论信息"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select
            v-model="queryParams.status"
            placeholder="全部"
            clearable
            style="width: 100px"
            @change="handleQuery"
          >
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已拒绝" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="search" @click="handleQuery">
            搜索
          </el-button>
          <el-button icon="refresh" @click="handleResetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="page-content" shadow="never">
      <div class="page-toolbar">
        <div class="page-toolbar__left">
          <el-button
            type="success"
            icon="plus"
            :disabled="ids.length === 0"
            @click="handleAudit()"
          >
            审核
          </el-button>
          <el-button
            type="danger"
            :disabled="ids.length === 0"
            icon="delete"
            @click="handleDelete()"
          >
            删除
          </el-button>
        </div>
      </div>

      <el-table
        v-loading="loading"
        highlight-current-row
        :data="tableData"
        border
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" align="center" fixed />
        <el-table-column
          label="文章标题"
          prop="articleTitle"
          width="220"
          show-overflow-tooltip
        />
        <el-table-column
          label="评论内容"
          prop="content"
          width="220"
          show-overflow-tooltip
        />
        <el-table-column label="状态" prop="status" width="220">
          <template #default="scope">
            <el-tag v-if="scope.row.status === 1" type="success">已通过</el-tag>
            <el-tag v-if="scope.row.status === 2" type="danger">已拒绝</el-tag>
            <el-tag v-if="scope.row.status === 0" type="info">待审核</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="发布时间" prop="createTime" width="220" />
        <el-table-column label="审核时间" prop="updateTime" width="220" />
        <el-table-column fixed="right" label="操作" align="center" width="220">
          <template #default="scope">
            <el-button
              type="primary"
              link
              size="small"
              icon="edit"
              @click.stop="handleAudit(scope.row)"
            >
              审核
            </el-button>
            <el-button
              type="danger"
              link
              size="small"
              icon="delete"
              @click.stop="handleDelete(scope.row.id)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <pagination
        v-if="total > 0"
        v-model:total="total"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        @pagination="fetchData"
      />
    </el-card>

    <el-dialog
      v-model="dialogState.visible"
      :title="dialogState.title"
      width="500px"
      @close="closeDialog"
    >
      <el-form
        ref="dataFormRef"
        :model="formData"
        :rules="rules"
        label-width="80px"
      >
        <el-form-item label="状态">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">通过</el-radio>
            <el-radio :value="2">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="handleSubmit">确 定</el-button>
          <el-button @click="closeDialog">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
defineOptions({
  name: "Dict",
  inheritAttrs: false,
});

import CommentAPI from "@/api/content/comment";
import type {
  CommentQueryParams,
  CommentItem,
  CommentForm,
} from "@/api/content/comment";
import type { FormInstance, FormRules } from "element-plus";
import router from "@/router";

// 表单引用
const queryFormRef = ref<FormInstance>();
const dataFormRef = ref<FormInstance>();

// 查询参数
const queryParams = reactive<userQueryParams>({
  pageNum: 1,
  pageSize: 10,
});

// 列表数据
const tableData = ref<userItem[]>();
const total = ref(0);
const loading = ref(false);
const ids = ref<string[]>([]);

// 弹窗状态
const dialogState = reactive({
  title: "",
  visible: false,
});

// 表单数据
const formData = reactive<userForm>({
  status: 1,
});

// 验证规则
const rules: FormRules = {};

/**
 * 加载评论列表数据
 */
function fetchData(): void {
  loading.value = true;
  CommentAPI.getPage(queryParams)
    .then((data) => {
      tableData.value = data.list;
      total.value = data.total ?? 0;
    })
    .finally(() => {
      loading.value = false;
    });
}

/**
 * 查询按钮点击事件
 */
function handleQuery(): void {
  queryParams.pageNum = 1;
  fetchData();
}

/**
 * 重置查询
 */
function handleResetQuery(): void {
  queryFormRef.value?.resetFields();
  queryParams.pageNum = 1;
  fetchData();
}

/**
 * 表格选择变化事件
 */
function handleSelectionChange(selection: userItem[]): void {
  ids.value = selection.map((item) => item.id);
}

/**
 * 新增按钮点击事件
 */
function handleCreateClick(): void {
  resetForm();
  dialogState.visible = true;
  dialogState.title = "新增评论";
}

/**
 * 审核按钮点击事件
 * @param row 评论信息
 */
function handleAudit(row: object): void {
  resetForm();
  dialogState.visible = true;
  dialogState.title = "审核评论";
  formData.id = row.id;
  formData.status = 1;
}

function resetForm(): void {
  dataFormRef.value?.clearValidate();
  formData.id = undefined;
  formData.name = undefined;
  formData.dictCode = undefined;
  formData.status = 1;
  formData.remark = undefined;
}

/**
 * 提交表单
 */
function handleSubmit(): void {
  const attrGroupIds = [formData.id || ids.value].join(",");
  const params = {
    ids: attrGroupIds,
    status: formData.status,
  };
  let str = "";
  formData.status === 1 ? (str = "审核成功") : (str = "已拒绝");
  CommentAPI.audit(params).then(() => {
    ElMessage.success("评论" + str);
    closeDialog();
    handleResetQuery();
  });
}

/**
 * 关闭弹窗
 */
function closeDialog(): void {
  dialogState.visible = false;
  dataFormRef.value?.resetFields();
  resetForm();
}

/**
 * 删除评论
 * @param id 评论ID
 */
function handleDelete(id?: number): void {
  const attrGroupIds = [id || ids.value].join(",");
  if (!attrGroupIds) {
    ElMessage.warning("请勾选删除项");
    return;
  }
  ElMessageBox.confirm("确认删除已选中的数据项?", "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  }).then(
    () => {
      CommentAPI.deleteByIds(attrGroupIds).then(() => {
        ElMessage.success("删除成功");
        handleResetQuery();
      });
    },
    () => {
      ElMessage.info("已取消删除");
    }
  );
}

/**
 * 打开评论数据页面
 * @param row 评论数据
 */
function openDictData(row: userItem): void {
  try {
    const route = router.resolve({
      name: "DictItem",
      query: { dictCode: row.dictCode, title: `【${row.name}】评论数据` },
    });
    if (route.matched.length === 0) {
      ElMessage.error("路由未注册，请刷新页面后重试");
      return;
    }
    router.push(route);
  } catch (error) {
    console.error("路由跳转失败:", error);
    ElMessage.error("页面跳转失败，请刷新页面后重试");
  }
}

onMounted(() => {
  handleQuery();
});
</script>
