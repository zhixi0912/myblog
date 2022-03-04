<template>
  <div class="web-w">
    <el-card class="box-card">
      <div slot="header" class="clearfix">
        <span>计数器</span>
        <el-button style="float: right; padding: 3px 0" type="text">操作按钮</el-button>
      </div>
      <div class="text item">
        <el-tag type="success">{{user}}</el-tag>
        <el-tag type="success">{{count}}</el-tag>
        <el-tag type="success">{{$store.state.count}}</el-tag>
        <el-button type="primary" icon="el-icon-minus" @click="remov" plain></el-button>
        <el-button type="primary" icon="el-icon-plus" @click="add" plain></el-button>
        <el-button type="primary" icon="el-icon-minus" @click="add2" plain>actions</el-button>
        <el-tag type="success">{{$store.getters.userName}}</el-tag>
        <el-tag type="success">{{userName}}</el-tag>
        <el-tag type="success">{{$store.state.cityModules.city}}</el-tag>
        <el-tag type="success">{{city}}</el-tag>
        <el-button type="primary" @click="toGetters" plain>全局getters</el-button>
      </div>
    </el-card>
  </div>
</template>

<script>
  import {mapState, mapMutations, mapActions, mapGetters} from 'vuex' //辅助函数
    export default {
        name: "h5-web",
        data(){
          return {

          }
        },
        computed:{
          ...mapState(['user', 'count']),
          ...mapState('cityModules',['city']),
          ...mapGetters(['userName']),
          ...mapGetters('loginModules',['getGlobalCity'])
        },
        methods:{
          ...mapMutations(['addCount','reduceCount']),
          ...mapActions(['asyncReduceCount']),
          ...mapActions('loginModules',['getGlobalActions']),
          add(){
            // this.$store.commit('addCount', {num:10})
            this.addCount({num:100})
          },
          remov(){
            // this.$store.commit('reduceCount',{num:10})
            this.reduceCount({num:100})
          },
          add2(){
            // this.$store.dispatch('asyncReduceCount',{num:33})
            this.asyncReduceCount({num:33})
          },
          toGetters(){
            // this.getGlobalCity()
            this.getGlobalActions()
          }
        }
    }
</script>

<style scoped>

</style>
