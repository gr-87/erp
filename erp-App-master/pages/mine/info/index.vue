<template>
  <view class="container">
    <uni-list>
      <uni-list-item showExtraIcon="true" :extraIcon="{type: 'person-filled'}" title="昵称" :rightText="user.nickName" />
      <uni-list-item showExtraIcon="true" :extraIcon="{type: 'phone-filled'}" title="手机号码" :rightText="user.phonenumber" />
      <uni-list-item showExtraIcon="true" :extraIcon="{type: 'email-filled'}" title="邮箱" :rightText="user.email" />
      <uni-list-item showExtraIcon="true" :extraIcon="{type: 'auth-filled'}" title="岗位" :rightText="postGroup" />
      <uni-list-item showExtraIcon="true" :extraIcon="{type: 'staff-filled'}" title="角色" :rightText="roleGroup" />
      <uni-list-item showExtraIcon="true" :extraIcon="{type: 'calendar-filled'}" title="创建日期" :rightText="user.createTime" />
    </uni-list>
  </view>
</template>

<script>
  export default {
    data() {
      return {
        user: {
          nickName: 'admin',
          phonenumber: '15888888888',
          email: 'admin@erp.com',
          createTime: '2026-01-18 10:58:15'
        },
        roleGroup: "超级管理员",
        postGroup: "董事长"
      }
    },
    onLoad() {
      // 暂时使用写死的数据，不调用后端接口
      // this.getUser()
    },
    methods: {
      // getUser() {
      //   getUserProfile().then(response => {
      //     this.user = response.data
      //     this.roleGroup = response.roleGroup
      //     this.postGroup = response.postGroup
      //   })
      // }
    }
  }
</script>

<style lang="scss">
  page {
    background-color: #ffffff;
  }
</style>
