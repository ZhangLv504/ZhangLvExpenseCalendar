package com.zhanglv.expense.domain

/** 业务校验失败异常，message 为可直接展示给用户的中文提示。 */
class LedgerException(message: String) : Exception(message)
