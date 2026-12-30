#!/usr/bin/env python3
"""Keep catalogue ordering policy in Domain and prevent compatibility wrappers returning."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
app = ROOT / 'app/src/main/java/com/rabie/tv2'
main_order = (app / 'features/catalogue/screen/MainOrder.kt').read_text()
browse = (app / 'features/main/navigation/MainBrowseProjection191.kt').read_text()
domain_policy = ROOT / 'domain/src/main/java/com/rabie/tv2/domain/catalogue/OrderPolicy.java'
domain_test = ROOT / 'tests/unit/domain/java/com/rabie/tv2/domain/catalogue/OrderPolicyTest.java'
legacy_regression = ROOT / 'tests/unit/domain/kotlin/com/rabie/tv2/domain/catalogue/LegacyOrderRegression156Test.kt'
project_inventory = (ROOT / 'docs/generated/PROJECT-FILES.tsv').read_text()
module_report = (ROOT / 'docs/generated/R5-FEATURE-DEPENDENCY-GRAPH.csv').read_text()

checks = {
    'ordering algorithm remains owned by platform-independent Domain': domain_policy.exists() and 'package com.rabie.tv2.domain.catalogue;' in domain_policy.read_text(),
    'catalogue item identity delegates directly to Domain': 'import com.rabie.tv2.domain.catalogue.OrderPolicy' in main_order and 'OrderPolicy.itemKey(c.id, c.n)' in main_order,
    'browse projection delegates group ordering directly to Domain': 'import com.rabie.tv2.domain.catalogue.OrderPolicy' in browse and 'RegionalGroupOrder.arrange(OrderPolicy.apply(groups, saved))' in browse,
    'no app compatibility facade or production references remain': not (app / 'compat/catalogue/OrderPolicy156.java').exists() and 'OrderPolicy156' not in main_order + browse,
    'Domain tests preserve legacy delimiter, ordering and refresh regressions': domain_test.exists() and all(token in domain_test.read_text() for token in ('literalLegacyDelimiter', 'serverRefreshDifferentOrderPreservesCustom', 'restoreOrderAfterSecondLoad')),
    'Domain regression test exercises Domain policy, not the removed facade': legacy_regression.exists() and 'OrderPolicy.legacy(stored)' in legacy_regression.read_text() and 'OrderPolicy156' not in legacy_regression.read_text(),
    'generated ownership inventory excludes the deleted facade': 'app/src/main/java/com/rabie/tv2/compat/catalogue/OrderPolicy156.java' not in project_inventory,
    'generated dependency graph contains no compatibility edge for ordering': 'OrderPolicy156' not in module_report and 'app-host:catalogue,compat,' not in module_report and 'app-host:main,compat,' not in module_report,
}
for label, passed in checks.items():
    print(('PASS' if passed else 'FAIL') + ': ' + label)
if not all(checks.values()):
    raise SystemExit(1)
print(f'ORDER_POLICY_DOMAIN_191_PASS: {len(checks)} checks')
