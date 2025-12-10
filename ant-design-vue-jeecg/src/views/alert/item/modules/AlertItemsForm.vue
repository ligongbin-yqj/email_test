<template>
  <a-spin :spinning='confirmLoading'>
    <j-form-container :disabled='formDisabled'>
      <a-form-model ref='form' :model='model' :rules='validatorRules' slot='detail'>
        <a-row>
          <a-col :span='24'>
            <a-form-model-item label='事项名称' :labelCol='labelCol' :wrapperCol='wrapperCol' prop='name'>
              <a-input v-model='model.name'  placeholder='请输入事项名称'></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span='24'>
            <a-form-model-item label='初始预警时间' :labelCol='labelCol' :wrapperCol='wrapperCol' prop='alertTime'>
              <j-date placeholder='请选择初始预警时间' v-model='model.alertTime' :show-time='true'
                      date-format='YYYY-MM-DD HH:mm' :disabled-date="disabledDate" style='width: 100%' />
            </a-form-model-item>
          </a-col>
          <a-col :span='24'>
            <a-form-model-item label='预警周期' :labelCol='labelCol' :wrapperCol='wrapperCol' prop='cycleType'>
              <j-dict-select-tag type='list' v-model='model.cycleType' dictCode='alert_cycle_type'
                                 placeholder='请选择预警周期' />
            </a-form-model-item>
          </a-col>
          <a-col :span='24' v-if='model.cycleType === "CUSTOMDAYS"'>
            <a-form-model-item label='自定义周期天数' :labelCol='labelCol' :wrapperCol='wrapperCol' prop='cycleDays'>
              <a-input v-model='model.cycleDays' placeholder='请输入周期天数,范围在1-365之间' style='width: 100%' />
            </a-form-model-item>
          </a-col>
          <a-col :span='24'>
            <a-form-model-item label='提醒次数' :labelCol='labelCol' :wrapperCol='wrapperCol' prop='alertCount'>
              <a-select v-model='model.alertCount' placeholder='请选择提醒次数' style='width: 100%'>
                <a-select-option v-for='count in 5' :key='count' :value='count'>{{ count }}</a-select-option>
              </a-select>
            </a-form-model-item>
          </a-col>
          <a-col :span='24'>
            <a-form-model-item label='提醒间隔时间' :labelCol='labelCol' :wrapperCol='wrapperCol'
                               prop='alertIntervalHours'>
              <a-input-number v-model='model.alertIntervalHours' placeholder='请输入提醒间隔时间,范围1-7小时' style='width: 100%' />
            </a-form-model-item>
          </a-col>
          <a-col :span='24'>
            <a-form-model-item label='提前提醒天数' :labelCol='labelCol' :wrapperCol='wrapperCol' prop='advanceDays'>
              <a-input-number v-model='model.advanceDays' placeholder='请输入提前提醒天数,范围0-30天' style='width: 100%' />
            </a-form-model-item>
          </a-col>
          <a-col :span='24'>
            <a-form-model-item label='接收人' :labelCol='labelCol' :wrapperCol='wrapperCol' prop='recipientIds'>
              <a-select v-model:value="model.recipientsAndType"
                        mode="multiple"
                        style="width: 100%"
                        placeholder="请选择接收人"
                        :options="recipientIds">
              </a-select>
            </a-form-model-item>
          </a-col>
          <a-col :span='24'>
            <a-form-model-item label='备注' :labelCol='labelCol' :wrapperCol='wrapperCol' prop='remark'>
              <a-input v-model='model.remark' placeholder='请输入备注'></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span='24'>
            <a-form-model-item label='启用状态' :labelCol='labelCol' :wrapperCol='wrapperCol' prop='enabled'>
              <j-switch v-model='model.enabled '></j-switch>
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
    </j-form-container>
  </a-spin>
</template>

<script>

import { getAction, httpAction } from '@api/manage'
import moment from 'dayjs'
export default {
  name: 'AlertItemsForm',
  components: {},
  props: {
    //表单禁用
    disabled: {
      type: Boolean,
      default: false,
      required: false
    }
  },

  data() {
    return {
      model: {
        enabled:'Y',
      },
      recipientIds:[],
      labelCol: {
        xs: { span: 24 },
        sm: { span: 5 }
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 }
      },
      confirmLoading: false,
      validatorRules: {
        name: [
          { required: true, message: '请输入事项名称!' },
          { type: 'string', max: 200, message: '最大长度不能超过200!' }
        ],
        alertTime: [
          { required: true, message: '请输入初始预警时间!' }
        ],
        cycleType: [
          { required: true, message: '请选择预警周期!' }
        ],
        cycleDays: [
          {
            pattern: /^(?:[1-9]\d?|[12]\d{2}|3[0-5]\d|36[0-5])$/,message:'请输入1-365位正整数'
          }
        ],
        alertCount: [
          {pattern: /^[1-5]$/,message:'请输入1-5位正整数'}
        ],
        advanceDays: [
          {pattern:/^(0|[1-9]|[12][0-9]|30)$/,message:'请输入0-30位正整数'}
        ],
        alertIntervalHours: [
          {pattern: /^[1-7]$/,message:'请输入1-7位正整数'}
        ],
        enabled:[
          {required: true}
        ]
      },
      url: {
        add: '/alert/alertItems/add',
        edit: '/alert/alertItems/edit',
        queryById: '/alert/alertItems/queryById'
      }
    }
  },
  computed: {
    formDisabled() {
      return this.disabled
    }
  },
  created() {
    //备份model原始值
    this.modelDefault = JSON.parse(JSON.stringify(this.model))
    this.getRecipientIds();
  },
  methods: {
    disabledDate: (current) => {
      // 不能选择当前时间以前的
      return current && current < moment().startOf('day')
    },
    add() {
      this.model = Object.assign({}, this.modelDefault)
      this.visible = true
    },
    getRecipientIds(){
      getAction(`/wechat/wechatConfig/getWechatList`,{}).then(res=>{
        if (res.success && res.result && res.result.length > 0) {
          let tempArr = [];
          for(let i = 0;i < res.result.length ; i++){
            let item = res.result[i];
            let type = item.type === "wechat" ? "微信" : "企业微信";
            let recipientId = item.type === "wechat" ? item.openId : item.groupId;
            tempArr.push({value:recipientId + "--" + item.type,label:item.username + "--" +type})
          }
          this.recipientIds = tempArr;
        }
      })
    },
    edit(record) {
      this.model = Object.assign({}, record)
      this.model.enabled =  this.model.enabled === "ENABLED" ? "Y" : "N";
      this.visible = true
    },
    submitForm() {
      const that = this
      // 触发表单验证
      this.$refs.form.validate(valid => {
        if (valid) {
          that.confirmLoading = true
          let httpurl = ''
          let method = ''
          if (!this.model.id) {
            httpurl += this.url.add
            method = 'post'
          } else {
            httpurl += this.url.edit
            method = 'put'
          }
          let obj = Object.assign({},this.model);
          obj.enabled = this.model.enabled ===  "Y" ? "ENABLED" : "DISABLED";
          httpAction(httpurl, obj, method).then((res) => {
            if (res.success) {
              that.$message.success(res.message)
              that.$emit('ok')
            } else {
              that.$message.warning(res.message)
            }
          }).finally(() => {
            that.confirmLoading = false
          })
        }

      })
    }
  }
}
</script>