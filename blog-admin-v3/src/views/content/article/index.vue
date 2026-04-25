<template>
  <div class="page-container">
    <el-card class="page-search" shadow="never">
      <el-form ref="queryFormRef" :model="queryParams" :inline="true">
        <el-form-item label="关键字" prop="title">
          <el-input
            v-model="queryParams.title"
            placeholder="文章标题"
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
            <el-option label="已发布" :value="1" />
            <el-option label="草稿" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select
            v-model="queryParams.categoryId"
            placeholder="分类"
            clearable
            style="width: 140px"
            @change="handleQuery"
          >
            <el-option
              v-for="item in categoryList"
              :label="item.name"
              :value="item.id"
              :key="item.id"
            />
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
          <el-button type="success" icon="plus" @click="handleCreateClick()">
            新增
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
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" fixed align="center" />
        <el-table-column
          label="文章标题"
          prop="title"
          width="220"
          show-overflow-tooltip
        >
          <template #default="scope">
            <el-button type="primary" link @click="openDictData(scope.row)">
              {{ scope.row.title }}
            </el-button>
          </template>
        </el-table-column>
        <el-table-column
          label="文章摘要"
          prop="summary"
          width="220"
          show-overflow-tooltip
        >
          <template #default="scope">
            <el-button type="primary" link @click="openDictData(scope.row)">
              {{ scope.row.summary }}
            </el-button>
          </template>
        </el-table-column>
        <el-table-column label="文章封面" prop="cover" width="220">
          <template #default="scope">
            <el-image
              style="width: 30px; height: 30px"
              :src="scope.row.cover"
              @error="handleImageError"
              :zoom-rate="1.2"
              :max-scale="7"
              :min-scale="0.2"
              :preview-src-list="[scope.row.cover]"
              show-progress
              preview-teleported
              fit="cover"
            />
          </template>
        </el-table-column>
        <el-table-column label="状态" prop="status" width="220">
          <template #default="scope">
            <el-switch
              v-model="scope.row.status"
              :active-value="1"
              :inactive-value="0"
              active-text="已发布"
              inactive-text="草稿"
              @change="handleStatusChange(scope.row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="分类" prop="categoryName" width="220" />
        <el-table-column label="作者" prop="authorName" width="220" />
        <el-table-column label="浏览量" prop="viewCount" width="120" />
        <el-table-column label="评论数" prop="commentCount" width="120" />
        <el-table-column label="点赞数" prop="likeCount" width="120" />
        <el-table-column label="收藏数" prop="collectCount" width="120" />
        <el-table-column label="分享数" prop="shareCount" width="120" />
        <el-table-column label="发布时间" prop="publishTime" width="220" />
        <el-table-column label="创建时间" prop="createTime" width="220" />
        <el-table-column label="更新时间" prop="updateTime" width="220" />
        <el-table-column fixed="right" label="操作" align="center" width="220">
          <template #default="scope">
            <el-button
              type="primary"
              link
              size="small"
              @click.stop="openDictData(scope.row)"
            >
              <template #icon>
                <Collection />
              </template>
              文章详情
            </el-button>

            <el-button
              type="primary"
              link
              size="small"
              icon="edit"
              @click.stop="handleEditClick(scope.row)"
            >
              编辑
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
        <el-form-item label="文章标题" prop="title">
          <el-input v-model="formData.title" placeholder="请输入文章标题" />
        </el-form-item>

        <el-form-item label="分类" prop="categoryId">
          <el-input v-model="formData.categoryId" placeholder="请输入分类" />
        </el-form-item>

        <el-form-item label="状态">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="文章封面">
          <el-input v-model="formData.cover" placeholder="请输入文章封面" />
        </el-form-item>
        <el-form-item label="文章摘要">
          <el-input
            v-model="formData.summary"
            type="textarea"
            placeholder="请输入文章摘要"
          />
        </el-form-item>
        <el-form-item label="文章内容">
          <el-input
            v-model="formData.content"
            type="textarea"
            placeholder="请输入文章内容"
          />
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

import ArticleAPI from "@/api/content/article";
import categoryAPI from "@/api/content/category";
import type {
  ArticleQueryParams,
  ArticleItem,
  ArticleForm,
} from "@/api/content/article";
import type { FormInstance, FormRules } from "element-plus";
import router from "@/router";

// 表单引用
const queryFormRef = ref<FormInstance>();
const dataFormRef = ref<FormInstance>();

// 查询参数
const queryParams = reactive<ArticleQueryParams>({
  pageNum: 1,
  pageSize: 10,
});

// 列表数据
const tableData = ref<ArticleItem[]>();
const total = ref(0);
const loading = ref(false);
const ids = ref<string[]>([]);

// 弹窗状态
const dialogState = reactive({
  title: "",
  visible: false,
});

// 表单数据
const formData = reactive<ArticleForm>({
  status: 1,
});

// 验证规则
const rules: FormRules = {
  title: [{ required: true, message: "请输入文章标题", trigger: "blur" }],
  summary: [{ required: true, message: "请输入文章摘要", trigger: "blur" }],
};
const handleImageError = (e: Event) => {
  console.log("图片加载失败", e);
};
// 分类列表
const categoryList = ref<Array<{ id: string | number; name: string }>>([]);
/**
 * 加载文章列表数据
 */
function fetchData(): void {
  loading.value = true;
  ArticleAPI.getArticleList(queryParams)
    .then((data) => {
      tableData.value = data.list;
      total.value = data.total ?? 0;
    })
    .finally(() => {
      loading.value = false;
    });
}

/**
 * 查询所有文章分类
 */
function getCategory(): void {
  loading.value = true;
  categoryAPI
    .getCategoryList()
    .then((res) => {
      // 从接口返回的data.list中获取分类数据
      categoryList.value = res.list || [];
    })
    .catch((error) => {
      ElMessage.error("加载分类列表失败");
      console.error("分类列表加载失败：", error);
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
  getCategory();
}
// 切换文章状态（草稿 / 已发布）
const handleStatusChange = async (row: any) => {
  try {
    // 这里调用你后端的更新接口
    await ArticleAPI.update(row);
    console.log("row--->", row.status);
    row.status === 1
      ? ElMessage.success("文章发布成功")
      : ElMessage.success("文章撤为草稿成功");
  } catch (err) {
    // 失败后回显
    row.status = row.status === "1" ? "0" : "1";
    ElMessage.error("文章发布失败");
  }
};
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
function handleSelectionChange(selection: ArticleItem[]): void {
  ids.value = selection.map((item) => item.id);
}

/**
 * 新增按钮点击事件
 */
function handleCreateClick(): void {
  // resetForm();
  // dialogState.visible = true;
  // dialogState.title = "新增文章";
  router.push("/content/detail");
}

/**
 * 编辑按钮点击事件
 * @param id 文章ID
 */
function handleEditClick(row: object): void {
  try {
    const route = router.resolve({
      name: "Detail",
      query: { id: row.id, title: `【${row.title}】文章数据` },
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
  dataFormRef.value?.validate((isValid) => {
    if (isValid) {
      loading.value = true;
      const id = formData.id;
      if (id) {
        ArticleAPI.update(id, formData)
          .then(() => {
            ElMessage.success("修改成功");
            closeDialog();
            handleQuery();
          })
          .finally(() => (loading.value = false));
      } else {
        ArticleAPI.create(formData)
          .then(() => {
            ElMessage.success("新增成功");
            closeDialog();
            handleQuery();
          })
          .finally(() => (loading.value = false));
      }
    }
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
 * 删除文章
 * @param id 文章ID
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
      ArticleAPI.deleteByIds(attrGroupIds).then(() => {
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
 * 打开文章数据页面
 * @param row 文章数据
 */
function openDictData(row: ArticleItem): void {
  try {
    const route = router.resolve({
      name: "Detail",
      query: { id: row.id, title: `【${row.title}】文章数据` },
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
