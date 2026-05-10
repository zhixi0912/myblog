<template>
  <el-dropdown trigger="click" @command="handleDarkChange">
    <el-icon :size="20">
      <component :is="currentThemeIcon" />
    </el-icon>
    <template #dropdown>
      <el-dropdown-menu>
        <!-- :disabled="settingsStore.theme === item.value" -->
        <el-dropdown-item
          v-for="item in theneList"
          :key="item.value"
          :command="item.value"
        >
          <el-icon>
            <component :is="item.component" />
          </el-icon>
          {{ item.label }}
        </el-dropdown-item>
      </el-dropdown-menu>
    </template>
  </el-dropdown>
</template>
<script setup lang="ts">
// import { useSettingsStore } from "@/stores";
import { ThemeEnum } from "@/enums/ThemeEnum";
import { Moon, Sunny, Monitor } from "@element-plus/icons-vue";

const { t } = useI18n();
// const settingsStore = useSettingsStore();

const theneList = [
  { label: t("login.light"), value: ThemeEnum.LIGHT, component: Sunny },
  { label: t("login.dark"), value: ThemeEnum.DARK, component: Moon },
  { label: t("login.auto"), value: ThemeEnum.AUTO, component: Monitor },
];

const currentThemeIcon = computed(() => {
  // if (settingsStore.theme === ThemeMode.AUTO) {
  //   return Monitor;
  // }

  // return settingsStore.resolvedTheme === ThemeMode.DARK ? Moon : Sunny;
  return Moon;
});

const handleDarkChange = (theme: ThemeMode) => {
  settingsStore.theme = theme;
};
</script>
