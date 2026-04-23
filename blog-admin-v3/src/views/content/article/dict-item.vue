<template>
  <div class="page-container">
    <!-- 顶部卡片 -->
    <el-card class="page-content" shadow="never">
      <!-- 工具栏：动态调整按钮 -->
      <div class="page-toolbar flex">
        <div class="page-toolbar__left">
          <!-- 新增模式：直接显示保存按钮；详情模式：显示编辑/取消编辑 -->
          <el-button
            v-if="isDetailMode && !editMode"
            type="primary"
            icon="edit"
            @click="toggleEditMode"
          >
            编辑文章
          </el-button>
          <el-button
            v-if="isDetailMode && editMode"
            type="warning"
            icon="close"
            @click="toggleEditMode"
          >
            取消编辑
          </el-button>

          <el-button
            v-if="editMode"
            type="success"
            icon="check"
            @click="handleSubmit"
          >
            {{ isDetailMode ? "保存文章" : "新增文章" }}
          </el-button>
        </div>

        <div class="page-toolbar__right">
          <el-button
            type="primary"
            icon="DArrowLeft"
            @click="handleBlock"
          >
            返回文章列表
          </el-button>
        </div>
      </div>

      <!-- 文章表单 -->
      <el-form
        ref="dataFormRef"
        :model="formData"
        :rules="rules"
        label-width="120px"
      >
        <!-- 标题 -->
        <el-form-item label="文章标题" prop="title">
          <el-input
            v-model="formData.title"
            :disabled="isDetailMode && !editMode"
            placeholder="请输入文章标题"
          />
        </el-form-item>

        <!-- 封面 -->
        <el-form-item label="文章封面">
          <div v-if="isDetailMode && !editMode && formData.cover">
            <!-- <el-image
              style="width: 120px; height: 120px"
              :src="formData.cover"
              fit="cover"
              preview-teleported
            /> -->
            <SingleImageUpload v-model="formData.cover" :disabled="isDetailMode && !editMode" />
          </div>
          <el-input
            v-else
            v-model="formData.cover"
            :disabled="isDetailMode && !editMode"
            placeholder="请输入封面URL"
          />
        </el-form-item>

        <!-- 摘要 -->
        <el-form-item label="文章摘要" prop="summary">
          <el-input
            v-model="formData.summary"
            :disabled="isDetailMode && !editMode"
            type="textarea"
            :rows="2"
            placeholder="请输入摘要"
          />
        </el-form-item>

        <!-- 内容 -->
        <el-form-item label="文章内容" prop="content">
          <!-- <el-input
            v-model="formData.content"
            :disabled="isDetailMode && !editMode"
            type="textarea"
            :rows="8"
            placeholder="请输入文章内容"
          /> -->
          <WangEditor v-model="formData.content" height="400px" :disabled="isDetailMode && !editMode" />
        </el-form-item>

        <!-- 分类：改造为下拉选择框 -->
        <el-form-item label="文章分类" prop="categoryId">
          <el-select
            v-model="formData.categoryId"
            :disabled="isDetailMode && !editMode"
            placeholder="请选择文章分类"
            filterable
            clearable
            :loading="loading"
          >
            <el-option
              v-for="category in categoryList"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            />
          </el-select>
        </el-form-item>

        <!-- 状态：开关按钮 -->
        <el-form-item label="状态" prop="status" v-if="editMode || !isDetailMode">
          <el-switch
            v-model="formData.status"
            :active-value="1"
            :inactive-value="0"
            active-text="已发布"
            inactive-text="草稿"
            style="--el-switch-active-color:#409eff;"
          />
        </el-form-item>
        <el-form-item label="状态" v-else>
          <el-tag :type="formData.status === '1' ? 'success' : 'info'">
            {{ formData.status === '1' ? "已发布" : "草稿" }}
          </el-tag>
        </el-form-item>

        <!-- 置顶：开关按钮 -->
        <el-form-item label="是否置顶" prop="isTop" v-if="editMode || !isDetailMode">
          <el-switch
            v-model="formData.isTop"
            :active-value="1"
            :inactive-value="0"
            active-text="是"
            inactive-text="否"
            style="--el-switch-active-color:#f56c6c;"
          />
        </el-form-item>
        <el-form-item label="是否置顶" v-else>
          <el-tag :type="formData.isTop === '1' ? 'danger' : 'info'">
            {{ formData.isTop === '1' ? "是" : "否" }}
          </el-tag>
        </el-form-item>

        <!-- 发布时间：新增模式可编辑，详情模式不可编辑 -->
        <el-form-item label="发布时间" prop="publishTime">
          <el-date-picker
            v-model="formData.publishTime"
            :disabled="isDetailMode && !editMode"
            type="datetime"
            placeholder="选择发布时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>

        <!-- 统计信息：仅详情模式显示 -->
        <el-form-item label="数据统计" v-if="isDetailMode">
          <div style="display: flex; gap: 10px">
            <el-tag type="info">浏览 {{ formData.viewCount }}</el-tag>
            <el-tag type="info">点赞 {{ formData.likeCount }}</el-tag>
            <el-tag type="info">收藏 {{ formData.collectCount }}</el-tag>
            <el-tag type="info">评论 {{ formData.commentCount }}</el-tag>
          </div>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import ArticleAPI from "@/api/content/article";
import categoryAPI from "@/api/content/category";
import type { ArticleForm } from "@/api/content/article";
import type { FormInstance, FormRules } from "element-plus";
import { ElMessage } from "element-plus";
import { onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";

const route = useRoute();
const router = useRouter();
const dataFormRef = ref<FormInstance>();

// 判断是否为详情模式（有id参数）
const isDetailMode = ref(!!route.query.id);
// 编辑模式：新增模式默认开启，详情模式默认关闭
const editMode = ref(!isDetailMode.value);
// 分类列表
const categoryList = ref<Array<{ id: string | number; name: string }>>([]);
// 加载状态
const loading = ref(true);

// 表单数据
const formData = ref<ArticleForm>({
  title: "",
  summary: "",
  content: "",
  cover: "",
  categoryId: undefined,
  authorId: undefined,
  status: 0, // 默认已发布
  isTop: 0, // 默认不置顶
  publishTime: "",
  viewCount: 0,
  likeCount: 0,
  collectCount: 0,
  commentCount: 0,
});

// 校验规则
const rules: FormRules = {
  title: [{ required: true, message: "请输入文章标题", trigger: "blur" }],
  content: [{ required: true, message: "请输入文章内容", trigger: "blur" }],
  categoryId: [{ required: true, message: "请选择文章分类", trigger: "change" }],
  status: [{ required: true, message: "请选择文章状态", trigger: "change" }],
  isTop: [{ required: true, message: "请选择是否置顶", trigger: "change" }],
  publishTime: [{ required: true, message: "请选择发布时间", trigger: "change" }],
};

/**
 * 加载文章详情
 */
function loadArticleDetail() {
  // 先加载分类列表
  getCategory();
  if (!isDetailMode.value) return; // 新增模式不加载详情
  const id = route.query.id;
  ArticleAPI.getArticleDetail(id).then((res) => {
    formData.value = res;
    // 兼容分类ID类型（确保和下拉框value类型一致）
    if (res.categoryId) {
      formData.value.categoryId = String(res.categoryId) || res.categoryId;
    }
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
 * 切换编辑模式
 */
function toggleEditMode() {
  editMode.value = !editMode.value;
}

/**
 * 提交保存/新增
 */
async function handleSubmit() {
  try {
    await dataFormRef.value?.validate();
    if (isDetailMode.value) {
      // 详情模式：更新文章
      await ArticleAPI.update(formData.value);
      ElMessage.success("保存成功");
      editMode.value = false;
      loadArticleDetail(); // 重新加载最新数据
    } else {
      // 新增模式：创建文章
      await ArticleAPI.create(formData.value);
      ElMessage.success("新增成功");
      router.push("/content/article"); // 新增后跳回列表
    }
  } catch (error) {
    ElMessage.error("提交失败，请检查表单");
  }
}

/**
 * 返回列表
 */
function handleBlock() {
  router.push("/content/article");
}

onMounted(() => {
  loadArticleDetail();
});
</script>

<style scoped>
.page-container {
  padding: 20px;
}
.page-content {
  padding: 20px;
}
.page-toolbar {
  margin-bottom: 20px;
  justify-content: space-between;
}
.flex {
  display: flex;
}

</style>