<template>
  <div class="page-container">
    <!-- 顶部卡片 -->
    <el-card class="page-content" shadow="never">
      <!-- 工具栏：切换编辑模式 + 保存 -->
      <div class="page-toolbar flex">
        <div class="page-toolbar__left">
          <el-button type="primary" icon="edit" @click="toggleEditMode">
            {{ editMode ? "取消编辑" : "编辑文章" }}
          </el-button>

          <el-button
            v-if="editMode"
            type="success"
            icon="check"
            @click="handleSubmit"
          >
            保存文章
          </el-button>
        </div>

        <div class="page-toolbar__right">
          <el-button
            v-if="!editMode"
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
            :disabled="!editMode"
            placeholder="请输入文章标题"
          />
        </el-form-item>

        <!-- 封面 -->
        <el-form-item label="文章封面">
          <div v-if="!editMode && formData.cover">
            <el-image
              style="width: 120px; height: 120px"
              :src="formData.cover"
              fit="cover"
              preview-teleported
            />
          </div>
          <el-input
            v-else
            v-model="formData.cover"
            :disabled="!editMode"
            placeholder="请输入封面URL"
          />
        </el-form-item>

        <!-- 摘要 -->
        <el-form-item label="文章摘要" prop="summary">
          <el-input
            v-model="formData.summary"
            :disabled="!editMode"
            type="textarea"
            :rows="2"
            placeholder="请输入摘要"
          />
        </el-form-item>

        <!-- 内容 -->
        <el-form-item label="文章内容" prop="content">
          <el-input
            v-model="formData.content"
            :disabled="!editMode"
            type="textarea"
            :rows="8"
            placeholder="请输入文章内容"
          />
        </el-form-item>

        <!-- 分类ID -->
        <el-form-item label="分类ID" prop="categoryId">
          <el-input
            v-model="formData.categoryId"
            :disabled="!editMode"
            placeholder="文章分类ID"
          />
        </el-form-item>

        <!-- 状态 -->
        <el-form-item label="状态">
          <el-tag :type="formData.status === 1 ? 'success' : 'info'">
            {{ formData.status === 1 ? "已发布" : "草稿" }}
          </el-tag>
        </el-form-item>

        <!-- 置顶 -->
        <el-form-item label="是否置顶">
          <el-tag :type="formData.isTop === 1 ? 'danger' : 'info'">
            {{ formData.isTop === 1 ? "是" : "否" }}
          </el-tag>
        </el-form-item>

        <!-- 发布时间 -->
        <el-form-item label="发布时间" prop="publishTime">
          <el-input
            v-model="formData.publishTime"
            :disabled="!editMode"
            placeholder="发布时间"
          />
        </el-form-item>

        <!-- 统计信息 -->
        <el-form-item label="数据统计">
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
import type { ArticleForm } from "@/api/content/article";
import type { FormInstance, FormRules } from "element-plus";

const route = useRoute();
const router = useRouter();
const dataFormRef = ref<FormInstance>();

// 编辑模式
const editMode = ref(false);

// 表单数据
const formData = ref<ArticleForm>({
  title: "",
  summary: "",
  content: "",
  cover: "",
  categoryId: undefined,
  authorId: undefined,
  status: 1,
  isTop: 0,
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
  categoryId: [{ required: true, message: "请选择分类", trigger: "blur" }],
};

/**
 * 加载文章详情
 */
function loadArticleDetail() {
  const id = route.query.id;
  ArticleAPI.getArticleDetail(id).then((res) => {
    formData.value = res;
  });
}

/**
 * 切换编辑模式
 */
function toggleEditMode() {
  editMode.value = !editMode.value;
}

/**
 * 提交保存
 */
function handleSubmit() {
  dataFormRef.value?.validate(async (valid) => {
    if (valid) {
      await ArticleAPI.update(formData.value);
      ElMessage.success("保存成功");
      editMode.value = false;
      loadArticleDetail();
    }
  });
}

function handleBlock() {
  router.push("/content/article");
}
onMounted(() => {
  loadArticleDetail();
});
</script>

<style scoped>
/* 完全沿用你现有样式 */
</style>
