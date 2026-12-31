-- 使用Redisson实现分布式锁, 此文件已废弃

-- KEYS[1]：锁的 key
-- ARGV[1]：当前线程的标识
-- 锁的值和自己的标识一致才删除
if (redis.call('get', KEYS[1]) == ARGV[1]) then
    return redis.call('del', KEYS[1])
end
return 0