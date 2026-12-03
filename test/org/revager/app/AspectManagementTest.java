package org.revager.app;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.revager.app.model.Data;
import org.revager.app.model.ResiData;
import org.revager.app.model.schema.Aspect;
import org.revager.app.model.schema.Review;
import org.revager.app.model.schema.Severities;

import static org.junit.jupiter.api.Assertions.*;

class AspectManagementTest {
	private AspectManagement aspectManagement;
	private ResiData resiData = Data.getInstance().getResiData();

	private Aspect createValidAspect() {
		Aspect aspect = new Aspect();
		aspect.setDescription("Test Desc");
		aspect.setDirective("Test Dir");
		aspect.setCategory("Test Category");

		return aspect;
	}

	/*
	 * Set a fresh review before each test
	 */
	@BeforeEach
	void setUp() {
		Review review = new Review();
		review.setSeverities(new Severities());
		review.getSeverities().getSeverities().addAll(Data.getDefLangSeverities());
		resiData.setReview(review);

		aspectManagement = Application.getInstance().getAspectMgmt();
	}

	/*
	 * should add a valid aspect to the aspect list
	 */
	@Test
	void testAddAspectValid() {
		Aspect aspect = createValidAspect();
		aspectManagement.addAspect(aspect);

		assertTrue(resiData.getReview().getAspects().contains(aspect));

	}

	/*
	 * should not add null to the list
	 */
	@Test
	void testAddAspectNull() {
		assertNull(aspectManagement.addAspect(null));
		assertTrue(resiData.getReview().getAspects().isEmpty());
	}

	/*
	 * adds the same aspect twice, the list should contain only one aspect
	 */
	@Test
	void testAddAspectListContainsAspect() {
		Aspect aspect = createValidAspect();
		aspectManagement.addAspect(aspect);
		aspectManagement.addAspect(aspect);
		assertEquals(1,resiData.getReview().getAspects().size());
	}

	/*
	 * should not add aspect because it already exists
	 */
	@Test
	void testAddAspectExistingAspect() {
		aspectManagement.addAspect(createValidAspect());
		assertNull(aspectManagement.addAspect(createValidAspect()));
	}

	/*
	 * should remove valid aspect
	 */
	@Test
	void testRemoveAspectValidAspect() {
		Aspect aspect = createValidAspect();
		aspectManagement.addAspect(aspect);
		aspectManagement.removeAspect(aspect);
		assertFalse(resiData.getReview().getAspects().contains(aspect));
	}

	/*
	 * must not remove an aspect that is not in the list
	 */
	@Test
	void testRemoveAspectNotInList() {
		Aspect aspect1 = createValidAspect();
		aspectManagement.addAspect(aspect1);
		Aspect aspect2 = createValidAspect(); // aspect2 has same attributes as aspect1, but is not added
		assertThrows(IllegalArgumentException.class,() -> aspectManagement.removeAspect(aspect2));
	}

	/*
	 * should throw exception because aspect is null
	 */
	@Test
	void testRemoveAspectNull() {
		Aspect aspect2 = null;
		assertThrows(IllegalArgumentException.class, () -> aspectManagement.removeAspect(aspect2));
	}

	/*
	 * should edit aspect
	 */
	@Test
	void testEditAspect() {
		Aspect aspect1 = createValidAspect();
		aspectManagement.addAspect(aspect1);
		Aspect aspect2 = createValidAspect();
		aspect2.setDescription("Test Description 2");
		assertTrue(aspectManagement.editAspect(aspect1,aspect2));
		assertTrue(resiData.getReview().getAspects().contains(aspect2));
		assertEquals("1", aspect2.getId());
		assertFalse(resiData.getReview().getAspects().contains(aspect1));
	}

	/*
	 * should not edit because aspect already exists
	 */
	@Test
	void testEditToExistingAspect() {
		Aspect aspect1 = createValidAspect();
		aspectManagement.addAspect(aspect1);
		Aspect aspect2 = createValidAspect();
		aspect2.setDescription("Test Description 2");
		aspectManagement.addAspect(aspect2);
		String idAspect1 = aspect1.getId();
		String idAspect2 = aspect2.getId();
		assertFalse(aspectManagement.editAspect(aspect2, createValidAspect()));
		assertTrue(resiData.getReview().getAspects().contains(aspect1));
		assertTrue(resiData.getReview().getAspects().contains(aspect2));
		assertTrue(resiData.getReview().getAspects().contains(aspect2));
		assertEquals(idAspect1, aspect1.getId());
		assertEquals(idAspect2, aspect2.getId());
	}

	/*
	 * should not edit because new aspect is null
	 */
	@Test
	void testEditAspectNewAspNull() {
		Aspect aspect = createValidAspect();
		aspectManagement.addAspect(aspect);
		assertFalse(aspectManagement.editAspect(aspect, null));
	}

	/*
	 * should throw exception because old asp is not in the aspects list
	 */
	@Test
	void testEditAspectOldAspNotInList() {
		Aspect newAsp = createValidAspect();
		newAsp.setDescription("Another Description");
		assertThrows(IllegalArgumentException.class, () -> aspectManagement.editAspect(createValidAspect(), newAsp));
	}

	/*
	 * should throw exception because old asp is null
	 */
	@Test
	void testEditAspectOldAspNull() {
		assertThrows(IllegalArgumentException.class, () -> aspectManagement.editAspect(null, createValidAspect()));
	}
}