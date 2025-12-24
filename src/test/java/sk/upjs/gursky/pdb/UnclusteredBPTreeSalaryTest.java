package sk.upjs.gursky.pdb;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.util.List;

import static org.junit.Assert.assertTrue;

public class UnclusteredBPTreeSalaryTest {

    private static final File INDEX_FILE = new File("person.unkl");
    private UnclusteredBPTreeSalary bptree;

    @Before
    public void setUp() throws Exception {
        bptree = UnclusteredBPTreeSalary.newTreeBulkLoading(INDEX_FILE);
    }

    @After
    public void tearDown() throws Exception {
        bptree.close();
        INDEX_FILE.delete();
    }

    @Test
    public void test() throws Exception {
        long time = System.currentTimeMillis();
        List<PersonEntry> result = bptree.unclusteredIntervalQuery(new SalaryKey(1), new SalaryKey(3000));
        time = System.currentTimeMillis() - time;

        System.out.println(result);
        System.out.println("search time: " + time + "ms, result size: " + result.size());

        assertTrue(result.size() > 0);
//		fail("required method 'intervalQuery' not implemented");
    }

    @Test public void testFirstEntries() {
        int count = 100;
        for (SalaryOffsetEntry entry: bptree) {
            System.out.println(entry);
            if (--count == 0) break;
        }
    }
}