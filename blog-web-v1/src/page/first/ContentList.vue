

<template>
  <div>
    <div>这是详情页</div>
    <h2 v-text="contentList.title"></h2>
    <p>作者：
      {{contentList.author.loginname}}　
      　发表于：{{$utils.goodTime(contentList.create_at)}}</p><hr>
    <article v-html="contentList.content"></article>
    <h3>网友回复：</h3>
    <ul>
      <li v-for="item in contentList.replies" :key="item">
        <p>
          评论者：{{item.author.loginname}}　　
          评论于：{{$utils.goodTime(item.create_at)}}</p>
        <article v-html="item.content"></article>
      </li>
    </ul>
  </div>
</template>

<script>
  export default {
    name: "ContentList",
    data () {
      return {
        id: this.$route.params.id,
        contentList: {}
      }
    },
    created () {
      this.getData()
    },
    methods: {
      getData () {
        this.$api.get('topic/' + this.id, null, res => {
          this.contentList = res.data
          console.log(this.contentList.author);
          console.log(this.contentList.replies);
        })
      }
    }
  }
</script>

<style scoped>

</style>

