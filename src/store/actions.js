

export default {
    asyncReduceCount(context,payload){
        setTimeout(()=>{
          context.commit('reduceCount',payload)
        },200)
      }
}
