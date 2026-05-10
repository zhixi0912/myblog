<!--
 * 基于 wangEditor-next 的富文本编辑器组件二次封装
 * 版权所属 © 2021-present 有来开源组织
 *
 * 开源协议：https://opensource.org/licenses/MIT
 * 项目地址：https://gitee.com/youlaiorg/vue3-element-admin
 *
 * 在使用时，请保留此注释，感谢您对开源的支持
-->

<template>
  <div style="z-index: 999; border: 1px solid var(--el-border-color)">
    <!-- 工具栏 -->
    <Toolbar
      v-if="editorRef && !disabled"
      :key="editorKey"
      :editor="editorRef"
      mode="simple"
      :default-config="toolbarConfig"
      style="border-bottom: 1px solid var(--el-border-color)"
    />
    <!-- 编辑器 -->
    <Editor
      :key="editorKey"
      v-model="modelValue"
      :style="{ height: height, overflowY: 'hidden', opacity: disabled ? 0.6 : 1, pointerEvents: disabled ? 'none' : 'auto' }"
      :default-config="editorConfig"
      mode="simple"
      @on-created="handleCreated"
      @on-change="handleChange"
    />
  </div>
</template>

<script setup lang="ts">
import "@wangeditor-next/editor/dist/css/style.css";
import { Toolbar, Editor } from "@wangeditor-next/editor-for-vue";
import { IToolbarConfig, IEditorConfig } from "@wangeditor-next/editor";

// 文件上传 API
import FileAPI from "@/api/file";

// 上传图片回调函数类型
type InsertFnType = (_url: string, _alt: string, _href: string) => void;

const props = defineProps({
  height: {
    type: String,
    default: "500px",
  },
  // ✅ 新增：禁用属性
  disabled: {
    type: Boolean,
    default: false,
  },
});

// 双向绑定
const modelValue = defineModel<string>({
  type: String,
  required: false,
  default: "",
});

// 编辑器实例
const editorRef = shallowRef();
const editorKey = ref(0);
const innerUpdating = ref(false);

// 工具栏配置
const toolbarConfig: Partial<IToolbarConfig> = {};

// 编辑器配置
const editorConfig: Partial<IEditorConfig> = {
  placeholder: "请输入内容..",
  MENU_CONF: {
    uploadImage: {
      async customUpload(file: File, insertFn: InsertFnType) {
        // ✅ 禁用时直接返回，不上传
        if (props.disabled) return; 
        const data = await FileAPI.uploadFile(file);
        insertFn(data.url, data.name, data.url);
      },
    } as any,
  },
  // ✅ 禁用时只读
  readOnly: props.disabled,
};

// 监听 disabled 变化，实时更新编辑器状态
watch(
  () => props.disabled,
  (newVal) => {
    if (editorRef.value) {
      // 切换只读状态
      editorRef.value.enable(!newVal); 
      // 同步内部配置
      editorConfig.readOnly = newVal;
    }
  },
  { immediate: true }
);

// 记录 editor 实例
const handleCreated = (editor: any) => {
  editorRef.value = editor;
  // 初始化时设置禁用状态
  if (props.disabled) {
    editor.enable(false);
  }
};

const handleChange = () => {
  innerUpdating.value = true;
  Promise.resolve().then(() => {
    innerUpdating.value = false;
  });
};

watch(
  () => modelValue.value,
  () => {
    if (innerUpdating.value || props.disabled) return; // 禁用时不重置编辑器
    editorRef.value = null;
    editorKey.value += 1;
  }
);

// 组件销毁时，及时销毁编辑器
onBeforeUnmount(() => {
  const editor = editorRef.value;
  if (editor == null) return;
  editor.destroy();
});
</script>