package de.clio.features.bookOverview.companionPdf

import de.clio.core.data.BookId
import de.clio.core.documentfile.CompanionPdfFinder
import de.clio.features.bookOverview.bottomSheet.BottomSheetItem
import de.clio.features.bookOverview.bottomSheet.BottomSheetItemViewModel
import de.clio.features.bookOverview.di.BookOverviewScope
import de.clio.navigation.Destination
import de.clio.navigation.Navigator
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.SingleIn

@SingleIn(BookOverviewScope::class)
@ContributesIntoSet(BookOverviewScope::class)
class CompanionPdfViewModel(
  private val finder: CompanionPdfFinder,
  private val navigator: Navigator,
) : BottomSheetItemViewModel {

  override suspend fun items(bookId: BookId): List<BottomSheetItem> {
    return if (finder.find(bookId.toUri()).isNotEmpty()) listOf(BottomSheetItem.CompanionPdf) else emptyList()
  }

  override suspend fun onItemClick(
    bookId: BookId,
    item: BottomSheetItem,
  ) {
    if (item == BottomSheetItem.CompanionPdf) {
      navigator.goTo(Destination.CompanionPdf(bookId))
    }
  }
}
