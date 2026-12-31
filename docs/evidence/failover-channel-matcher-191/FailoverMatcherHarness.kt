import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.failover.FailoverChannelMatcher191
fun c(n:String,g:String="Live",deleted:Boolean=false)=ChannelRecord().also{it.n=n;it.g=g;it.pid="root";it.isDeleted=deleted}
fun main(){
 val partial=c("Sports Extra"); val exact=c("Sports")
 check(FailoverChannelMatcher191.find(listOf(partial,exact),"Sports","live")===exact)
 val first=c("Sports HD"); val second=c("International Sports")
 check(FailoverChannelMatcher191.find(listOf(first,second),"Sports","live")===first)
 check(FailoverChannelMatcher191.find(listOf(first),"Sports HD Extra","live")===first)
 check(FailoverChannelMatcher191.find(listOf(c("Sports",deleted=true),c("Sports","Movies")),"Sports","live")==null)
 check(FailoverChannelMatcher191.find(listOf(c("News")),"Sports","live")==null)
 println("FAILOVER_MATCHER_RUNTIME_HARNESS_PASS: 5 scenarios")
}
