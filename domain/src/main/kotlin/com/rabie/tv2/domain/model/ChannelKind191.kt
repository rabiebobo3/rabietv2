package com.rabie.tv2.domain.model

/** Legacy classification policy, including locale-sensitive case folding. */
object ChannelKind191 {
@JvmStatic fun classify(c: ChannelRecord?): String { if (c == null) return       "live"      ; var g: String = (if (c.g != null) c.g.toLowerCase() else     ""    ); if (      "1"      .equals(c.isF)) return       "series"      ; if (g.contains(      "movie"      ) || g.contains(      "أفلام"      ) || g.contains(      "افلام"      )) return       "movie"      ; if (g.contains(      "series"      ) || g.contains(      "مسلسل"      ) || g.contains(      "حلقات"      ) || g.contains(      "المسلسلات"      ) || (c.pid != null && !c.pid.equals(      "root"      )) || (c.id != null && (c.id.contains(      "series"      ) || c.id.contains(      "season"      )))) return       "series"      ; return       "live"      ; }
}
